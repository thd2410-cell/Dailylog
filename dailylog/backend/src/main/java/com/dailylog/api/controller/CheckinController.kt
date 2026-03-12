package com.dailylog.api.controller

import com.dailylog.domain.model.*
import com.dailylog.domain.repository.*
import java.time.ZoneOffset
import com.dailylog.infrastructure.ai.*
import com.dailylog.infrastructure.observability.ApiMetrics
import com.dailylog.infrastructure.ratelimit.RateLimitKey
import com.dailylog.infrastructure.ratelimit.RateLimitService
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Async
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class StartCheckinReq(val dateLocal: String = LocalDate.now().toString(), val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)

data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int)

data class FinishReq(val sessionId: String, val ragSnippets: List<String> = emptyList(), val stylePrefs: Map<String, String> = mapOf("tone" to "warm"))

data class YesterdayRatingReq(val rating: Int, val comment: String? = null)

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/checkin")
class CheckinController(
    private val sessionRepo: CheckinSessionRepository,
    private val turnRepo: CheckinTurnRepository,
    private val diaryRepo: DiaryEntryRepository,
    private val settingsRepo: UserSettingsRepository,
    private val dailyRatingRepo: DailyRatingRepository,
    private val calEventRepo: CalendarEventRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
) {
    private val SLOTS = listOf("event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection")
    private val MIN_FILLED_FOR_DIARY = 5  // 5개 이상 슬롯 채워야 일기 생성 가능

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    fun start(@Valid @RequestBody req: StartCheckinReq): StartCheckinRes {
        val userId = SecurityUtils.currentUserId()
        val d = LocalDate.parse(req.dateLocal)

        val existing = sessionRepo.findByUserIdAndDateLocal(userId, d)
        if (existing != null) {
            return StartCheckinRes(existing.sessionId.toString(), existing.status, existing.turnCount, existing.turnLimit)
        }
        val sess = sessionRepo.save(CheckinSession(
            userId    = userId,
            dateLocal = d,
            turnLimit = if (req.mode == "quick") 3 else 7,
        ))
        return StartCheckinRes(sess.sessionId.toString(), "active", 0, sess.turnLimit)
    }

    @GetMapping("/next")
    fun next(
        @RequestParam(required = false) sessionId: String?,
        @RequestParam(name = "session_id", required = false) sessionIdSnake: String?,
    ): AiCheckinNextRes {
        val sid    = sessionId ?: sessionIdSnake ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required")
        val userId = SecurityUtils.currentUserId()

        val rl = rateLimitService.check(userId, RateLimitKey.CHECKIN_QUESTION)
        if (!rl.allowed) {
            metrics.recordRateLimit(userId.toString(), "checkin_question")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "일일 질문 한도(${rl.limit}회)에 도달했어요.")
        }

        val sess = sessionRepo.findById(UUID.fromString(sid))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "session not found") }

        if (sess.status != "active")
            return AiCheckinNextRes("finish", null, null, null, null, null, null, "session_done")

        val missing = SLOTS.filter { it !in sess.filledSlots.keys }
        val aiReq = AiCheckinNextReq(
            userKey   = userId.toString(),
            sessionId = sid,
            dateLocal = sess.dateLocal.toString(),
            state = mapOf(
                "filled_slots"  to sess.filledSlots,
                "missing_slots" to missing,
                "turn_count"    to sess.turnCount,
                "turn_limit"    to sess.turnLimit,
            ),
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
        val sess = sessionRepo.findById(UUID.fromString(req.sessionId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        require(sess.userId == userId) { throw ResponseStatusException(HttpStatus.FORBIDDEN) }

        turnRepo.save(CheckinTurn(
            sessionId   = sess.sessionId,
            slot        = req.slot,
            questionText = req.questionText,
            answerPayload = req.answerPayload,
        ))

        val updated = sess.filledSlots.toMutableMap()
        updated[req.slot] = req.answerPayload
        sess.filledSlots = updated
        sess.turnCount++

        // 7턴 완료 또는 전체 슬롯 채움 시 세션 종료
        if (sess.turnCount >= sess.turnLimit || updated.size >= SLOTS.size) {
            sess.status = "finished"
        }
        sessionRepo.save(sess)

        return AnswerRes(
            ok         = true,
            turnCount  = sess.turnCount,
            status     = sess.status,
            filledCount = updated.size,
        )
    }

    @PostMapping("/finish")
    fun finish(@Valid @RequestBody req: FinishReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()

        val rl = rateLimitService.check(userId, RateLimitKey.DIARY_GENERATE)
        if (!rl.allowed) {
            metrics.recordRateLimit(userId.toString(), "diary_generate")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "일일 일기 생성 한도(${rl.limit}회)에 도달했어요.")
        }

        val sess = sessionRepo.findById(UUID.fromString(req.sessionId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        require(sess.userId == userId) { throw ResponseStatusException(HttpStatus.FORBIDDEN) }

        if (sess.filledSlots.size < MIN_FILLED_FOR_DIARY)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "need_more_slots")

        val settings    = settingsRepo.findById(userId).orElse(null)
        val rawSlots    = sess.filledSlots
        val slotsToSend = if (settings?.serverStoreRawDiary == false) maskSensitive(rawSlots) else rawSlots

        val aiReq = AiDiaryGenerateReq(
            userKey     = userId.toString(),
            sessionId   = req.sessionId,
            slots       = slotsToSend,
            ragSnippets = req.ragSnippets,
            stylePrefs  = req.stylePrefs,
        )

        val aiRes = try {
            aiClient.diaryGenerate(aiReq)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "일기 생성에 실패했어요. 잠시 후 다시 시도해주세요.")
        }

        val contentToStore = if (settings?.serverStoreRawDiary == false) "" else aiRes.content

        val entry = diaryRepo.save(DiaryEntry(
            userId          = userId,
            sessionId       = sess.sessionId,
            title           = aiRes.title,
            content         = contentToStore,
            highlights      = aiRes.highlights,
            challenges      = aiRes.challenges,
            tomorrowAction  = aiRes.tomorrowAction,
            tags            = aiRes.tags.toTypedArray(),
            moodVector      = aiRes.moodVector,
            dominantEmotion = aiRes.dominantEmotion,
            ekmanEmotions   = aiRes.ekmanEmotions,
            wellnessMetrics = aiRes.wellnessMetrics,
            modelVersion    = aiRes.modelVersion,
        ))

        sess.status = "generated"
        sessionRepo.save(sess)

        // tomorrow_action.has_schedule = true → 캘린더 자동 생성
        val hasSchedule = aiRes.tomorrowAction["has_schedule"] as? Boolean ?: false
        if (hasSchedule) {
            val tomorrowText = aiRes.tomorrowAction["text"]?.toString() ?: ""
            if (tomorrowText.isNotBlank()) {
                val tomorrow = LocalDate.now().plusDays(1)
                calEventRepo.save(CalendarEvent(
                    userId      = userId,
                    dateLocal   = tomorrow,
                    title       = tomorrowText.take(100),
                    description = "일기에서 자동 생성된 일정",
                    source      = "ai_auto",
                    entryId     = entry.entryId,
                ))
            }
        }

        // 임베딩 비동기
        triggerEmbedAsync(entry.entryId.toString(), aiRes.content, aiRes.tags)

        return mapOf(
            "entry_id" to entry.entryId.toString(),
            "diary"    to aiRes,
        )
    }

    @Async
    fun triggerEmbedAsync(entryId: String, content: String, tags: List<String>) {
        aiClient.embedEntry(AiEmbedReq(entryId, content, tags))
    }

    // ci-f-001: 전날 할 일 조회
    @GetMapping("/yesterday-todos")
    fun yesterdayTodos(): Map<String, Any> {
        val userId    = SecurityUtils.currentUserId()
        val yesterday = LocalDate.now().minusDays(1)
        val from = yesterday.atStartOfDay().atOffset(ZoneOffset.UTC)
        val to   = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC)
        val entries = diaryRepo.findByUserIdAndMonth(userId, from, to)
        val todo = entries.firstOrNull()?.tomorrowAction ?: emptyMap<String, Any>()
        val alreadyRated = dailyRatingRepo.findByUserIdAndDateLocal(userId, yesterday) != null
        return mapOf(
            "date"             to yesterday.toString(),
            "tomorrow_action"  to todo,
            "already_rated"    to alreadyRated,
        )
    }

    // ci-f-001: 전날 별점 저장 (0-10 = half-star 0.0~5.0 * 2)
    @PostMapping("/yesterday-rating")
    @ResponseStatus(HttpStatus.CREATED)
    fun saveYesterdayRating(@Valid @RequestBody req: YesterdayRatingReq): Map<String, Boolean> {
        val userId    = SecurityUtils.currentUserId()
        val yesterday = LocalDate.now().minusDays(1)
        if (dailyRatingRepo.findByUserIdAndDateLocal(userId, yesterday) != null)
            throw ResponseStatusException(HttpStatus.CONFLICT, "already_rated")
        if (req.rating < 0 || req.rating > 10)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rating_out_of_range")
        dailyRatingRepo.save(DailyRating(
            userId    = userId,
            dateLocal = yesterday,
            rating    = req.rating,
            comment   = req.comment,
        ))
        return mapOf("ok" to true)
    }

    // ── 고정 폴백 질문 ──────────────────────────────────────────────────────────
    private fun fallbackQuestion(slot: String) = AiCheckinNextRes(
        type         = "next_question",
        slot         = slot,
        question     = FALLBACK_MAP[slot] ?: "오늘 하루 어땠나요?",
        inputType    = "text",
        choices      = null,
        scale        = null,
        reason       = null,
        modelVersion = "fallback-v1",
    )

    private val FALLBACK_MAP = mapOf(
        "event"      to "오늘 가장 기억에 남는 일을 짧게 알려줘.",
        "emotion"    to "그때 어떤 감정이었어?",
        "cause"      to "그 감정이 생긴 이유가 뭐였을까?",
        "highlight"  to "오늘 중 가장 좋았던 순간은?",
        "challenge"  to "오늘 힘들었던 점이 있었어?",
        "tomorrow"   to "내일 하고 싶은 일이 있어?",
        "reflection" to "오늘 하루를 한마디로 표현하면?",
    )

    private fun maskSensitive(slots: Map<String, Any>): Map<String, Any> =
        slots.mapValues { (k, v) ->
            if (k == "event" || k == "reflection") mapOf("text" to "[마스킹됨]")
            else v
        }
}
