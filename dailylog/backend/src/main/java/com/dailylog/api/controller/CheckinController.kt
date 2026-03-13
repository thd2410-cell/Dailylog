package com.dailylog.api.controller

import com.dailylog.domain.model.*
import com.dailylog.domain.repository.*
import com.dailylog.infrastructure.ai.*
import com.dailylog.infrastructure.observability.ApiMetrics
import com.dailylog.infrastructure.ratelimit.RateLimitKey
import com.dailylog.infrastructure.ratelimit.RateLimitService
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Async
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.OffsetDateTime

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class StartCheckinReq(val dateLocal: String = LocalDate.now().toString(), val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)

data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int)

data class FinishReq(
    val sessionId: String,
    val ragSnippets: List<String> = emptyList(),
    val stylePrefs: Map<String, String> = mapOf("tone" to "warm"),
)

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/checkin")
class CheckinController(
    private val sessionRepo: ConversationSessionRepository,
    private val messageRepo: ConversationMessageRepository,
    private val diaryRepo: DiaryRepository,
    private val todoRepo: TodoItemRepository,
    private val insightRepo: DailyInsightRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
) {
    private val SLOTS = listOf("event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection")
    private val MIN_FILLED_FOR_DIARY = 5
    private val TURN_LIMIT = 7

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    fun start(@Valid @RequestBody req: StartCheckinReq): StartCheckinRes {
        val userId = SecurityUtils.currentUserId()
        val d = LocalDate.parse(req.dateLocal)

        val existing = sessionRepo.findByUserIdAndSessionDate(userId, d)
        if (existing != null) {
            val turnCount = (messageRepo.countBySessionId(existing.sessionId) / 2).toInt()
            val status = when {
                existing.isCompleted && diaryRepo.findByUserIdAndSessionId(userId, existing.sessionId) != null -> "generated"
                existing.isCompleted -> "finished"
                else -> "active"
            }
            return StartCheckinRes(existing.sessionId.toString(), status, turnCount, TURN_LIMIT)
        }

        val sess = sessionRepo.save(ConversationSession(userId = userId, sessionDate = d))
        return StartCheckinRes(sess.sessionId.toString(), "active", 0, TURN_LIMIT)
    }

    @GetMapping("/next")
    fun next(
        @RequestParam(required = false) sessionId: String?,
        @RequestParam(name = "session_id", required = false) sessionIdSnake: String?,
    ): AiCheckinNextRes {
        val sidStr = sessionId ?: sessionIdSnake
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required")
        val sid    = sidStr.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")
        val userId = SecurityUtils.currentUserId()

        val rl = rateLimitService.check(userId, RateLimitKey.CHECKIN_QUESTION)
        if (!rl.allowed) {
            metrics.recordRateLimit(userId.toString(), "checkin_question")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "일일 질문 한도(${rl.limit}회)에 도달했어요.")
        }

        val sess = sessionRepo.findById(sid)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "session not found") }

        if (sess.isCompleted)
            return AiCheckinNextRes("finish", null, null, null, null, null, null, "session_done")

        val messages   = messageRepo.findBySessionIdOrderByCreatedAt(sid)
        val turnCount  = (messages.size / 2).coerceAtLeast(0)
        val missing    = SLOTS.filter { it !in sess.slotStatusJson.keys }
        val history    = messages.map { mapOf("role" to it.role, "content" to it.content) }

        val aiReq = AiCheckinNextReq(
            userKey   = userId.toString(),
            sessionId = sid.toString(),
            dateLocal = sess.sessionDate.toString(),
            state = mapOf(
                "filled_slots"  to sess.slotStatusJson,
                "missing_slots" to missing,
                "turn_count"    to turnCount,
                "turn_limit"    to TURN_LIMIT,
            ),
            conversationHistory = history,
        )
        return try {
            aiClient.checkinNext(aiReq)
        } catch (e: Exception) {
            fallbackQuestion(missing.firstOrNull() ?: "reflection")
        }
    }

    @PostMapping("/answer")
    fun answer(@Valid @RequestBody req: AnswerReq): AnswerRes {
        val userId = SecurityUtils.currentUserId()
        val sid    = req.sessionId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")
        val sess   = sessionRepo.findById(sid)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (sess.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)

        // 대화 메시지 저장 (assistant 질문 + user 답변)
        messageRepo.save(ConversationMessage(sessionId = sid, role = "assistant", content = req.questionText))
        val answerText = req.answerPayload["text"]?.toString()
            ?: req.answerPayload.values.firstOrNull()?.toString() ?: ""
        messageRepo.save(ConversationMessage(sessionId = sid, role = "user", content = answerText))

        val updated = sess.slotStatusJson.toMutableMap()
        updated[req.slot] = req.answerPayload
        sess.slotStatusJson = updated
        sess.updatedAt = OffsetDateTime.now()

        val turnCount = (messageRepo.countBySessionId(sid) / 2).toInt()
        if (turnCount >= TURN_LIMIT || updated.size >= SLOTS.size) {
            sess.isCompleted = true
        }
        sessionRepo.save(sess)

        return AnswerRes(
            ok          = true,
            turnCount   = turnCount,
            status      = if (sess.isCompleted) "finished" else "active",
            filledCount = updated.size,
        )
    }

    @PostMapping("/finish")
    @Transactional
    fun finish(@Valid @RequestBody req: FinishReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val sid    = req.sessionId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")

        val rl = rateLimitService.check(userId, RateLimitKey.DIARY_GENERATE)
        if (!rl.allowed) {
            metrics.recordRateLimit(userId.toString(), "diary_generate")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "일일 일기 생성 한도(${rl.limit}회)에 도달했어요.")
        }

        val sess = sessionRepo.findById(sid)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (sess.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)

        // 이미 일기가 있으면 insight와 함께 완전한 응답 반환
        val existing = diaryRepo.findByUserIdAndSessionId(userId, sid)
        if (existing != null) {
            val insight = insightRepo.findByUserIdAndSessionId(userId, sid)
            return mapOf(
                "entry_id" to existing.diaryId.toString(),
                "diary" to mapOf(
                    "title"            to existing.title,
                    "content"          to (existing.body ?: ""),
                    "tags"             to existing.tags,
                    "highlights"       to existing.highlights,
                    "challenges"       to existing.challenges,
                    "ekman_emotions"   to (insight?.ekmanEmotions  ?: emptyMap<String, Double>()),
                    "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                    "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
                    "tomorrow_action"  to emptyMap<String, Any>(),
                    "mood_vector"      to emptyMap<String, Double>(),
                    "model_version"    to "diary-v2",
                ),
            )
        }

        if (sess.slotStatusJson.size < MIN_FILLED_FOR_DIARY)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "need_more_slots")

        val aiReq = AiDiaryGenerateReq(
            userKey    = userId.toString(),
            sessionId  = sid.toString(),
            slots      = sess.slotStatusJson,
            ragSnippets = req.ragSnippets,
            stylePrefs  = req.stylePrefs,
        )

        val aiRes = try {
            aiClient.diaryGenerate(aiReq)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "일기 생성에 실패했어요. 잠시 후 다시 시도해주세요.")
        }

        val diary = diaryRepo.save(Diary(
            sessionId  = sid,
            userId     = userId,
            title      = aiRes.title,
            body       = aiRes.content,
            tags       = aiRes.tags,
            highlights = aiRes.highlights,
            challenges = aiRes.challenges,
        ))

        sess.isCompleted = true
        sess.updatedAt   = OffsetDateTime.now()
        sessionRepo.save(sess)

        // 웰니스 지표로 selected_axis 결정 (가장 낮은 축)
        val wellness = aiRes.wellnessMetrics.ifEmpty {
            mapOf("stability" to 0.5, "achievement" to 0.5, "energy" to 0.5,
                  "connection" to 0.5, "joy" to 0.5, "ease" to 0.5)
        }
        val selectedAxis = wellness.minByOrNull { it.value }?.key ?: "stability"

        // DailyInsight 저장
        insightRepo.save(DailyInsight(
            sessionId      = sid,
            userId         = userId,
            ekmanEmotions  = aiRes.ekmanEmotions,
            wellnessScores = wellness,
            selectedAxis   = selectedAxis,
        ))

        // tomorrow_action → todo_item 저장
        val hasSchedule = aiRes.tomorrowAction["has_schedule"] as? Boolean ?: false
        if (hasSchedule) {
            val text = aiRes.tomorrowAction["text"]?.toString() ?: ""
            if (text.isNotBlank()) {
                todoRepo.save(TodoItem(
                    userId    = userId,
                    sessionId = sid,
                    content   = text.take(255),
                    dueDate   = OffsetDateTime.now().plusDays(1),
                ))
            }
        }

        // 임베딩 비동기
        triggerEmbedAsync(diary.diaryId.toString(), aiRes.content, aiRes.tags)

        return mapOf(
            "entry_id" to diary.diaryId.toString(),
            "diary"    to aiRes,
        )
    }

    @Async
    fun triggerEmbedAsync(entryId: String, content: String, tags: List<String>) {
        aiClient.embedEntry(AiEmbedReq(entryId, content, tags))
    }

    // 전날 할 일 조회
    @GetMapping("/yesterday-todos")
    fun yesterdayTodos(): Map<String, Any> {
        val userId    = SecurityUtils.currentUserId()
        val yesterday = LocalDate.now().minusDays(1)
        val session   = sessionRepo.findByUserIdAndSessionDate(userId, yesterday)
        val todos     = if (session != null)
            todoRepo.findByUserIdAndSessionId(userId, session.sessionId)
        else emptyList()

        return mapOf(
            "date"  to yesterday.toString(),
            "todos" to todos.map { mapOf(
                "todo_id"  to it.todoId.toString(),
                "content"  to it.content,
                "due_date" to (it.dueDate?.toString() ?: ""),
            )},
        )
    }

    // ── 폴백 질문 ──────────────────────────────────────────────────────────────
    private fun fallbackQuestion(slot: String) = AiCheckinNextRes(
        type         = "next_question",
        slot         = slot,
        question     = FALLBACK_MAP[slot] ?: "오늘 하루 어땠나요?",
        inputType    = if (slot == "emotion") "choice+scale" else "text",
        choices      = if (slot == "emotion") listOf("기쁨","만족","평온","불안","짜증","슬픔","무기력","뿌듯","설렘","기타") else null,
        scale        = if (slot == "emotion") mapOf("min" to 0, "max" to 5) else null,
        reason       = null,
        modelVersion = "fallback-v1",
    )

    private val FALLBACK_MAP = mapOf(
        "event"      to "오늘 가장 기억에 남는 일을 짧게 알려줘.",
        "emotion"    to "그때 어떤 감정이었어? 강도도 알려줘.",
        "cause"      to "그 감정이 생긴 이유가 뭐였을까?",
        "highlight"  to "오늘 중 가장 좋았던 순간은?",
        "challenge"  to "오늘 힘들었던 점이 있었어?",
        "tomorrow"   to "내일 하고 싶은 일이 있어?",
        "reflection" to "오늘 하루를 한마디로 표현하면?",
    )
}
