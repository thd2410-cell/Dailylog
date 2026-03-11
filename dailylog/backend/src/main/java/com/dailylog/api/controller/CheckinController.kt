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
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.UUID

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class StartCheckinReq(val dateLocal: String = LocalDate.now().toString(), val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)

data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String)

data class FinishReq(val sessionId: String, val ragSnippets: List<String> = emptyList(), val stylePrefs: Map<String, String> = mapOf("tone" to "warm"))

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/checkin")
class CheckinController(
    private val sessionRepo: CheckinSessionRepository,
    private val turnRepo: CheckinTurnRepository,
    private val diaryRepo: DiaryEntryRepository,
    private val settingsRepo: UserSettingsRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
) {
    private val SLOTS = listOf("event","emotion","cause","highlight","challenge","tomorrow","reflection")

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    fun start(@Valid @RequestBody req: StartCheckinReq): StartCheckinRes {
        val userId = SecurityUtils.currentUserId()
        val d = LocalDate.parse(req.dateLocal)

        val existing = sessionRepo.findByUserIdAndDateLocal(userId, d)
        if (existing != null) {
            return StartCheckinRes(existing.sessionId.toString(), existing.status, existing.turnCount, existing.turnLimit)
        }
        val sess = sessionRepo.save(CheckinSession(userId = userId, dateLocal = d, turnLimit = if (req.mode == "quick") 3 else 7))
        return StartCheckinRes(sess.sessionId.toString(), "active", 0, sess.turnLimit)
    }

    @GetMapping("/next")
    fun next(@RequestParam(required = false) sessionId: String?, @RequestParam(name = "session_id", required = false) sessionIdSnake: String?): AiCheckinNextRes {
        val sid = sessionId ?: sessionIdSnake ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required")
        val userId = SecurityUtils.currentUserId()

        // Rate limit 체크
        val rl = rateLimitService.check(userId, RateLimitKey.CHECKIN_QUESTION)
        if (!rl.allowed) {
            metrics.recordRateLimit(userId.toString(), "checkin_question")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "일일 질문 한도(${rl.limit}회)에 도달했어요.")
        }

        val sess = sessionRepo.findById(UUID.fromString(sid))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "session not found") }

        if (sess.status != "active") return AiCheckinNextRes("finish", null, null, null, null, null, "session_done", null)

        val missing = SLOTS.filter { it !in (sess.filledSlots.keys) }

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
            // AI 장애 시 고정 폴백 질문
            fallbackQuestion(missing.firstOrNull() ?: "reflection")
        }
    }

    @PostMapping("/answer")
    fun answer(@Valid @RequestBody req: AnswerReq): AnswerRes {
        val userId = SecurityUtils.currentUserId()
        val sess = sessionRepo.findById(UUID.fromString(req.sessionId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        require(sess.userId == userId) { throw ResponseStatusException(HttpStatus.FORBIDDEN) }

        turnRepo.save(CheckinTurn(sessionId = sess.sessionId, slot = req.slot, questionText = req.questionText, answerPayload = req.answerPayload))

        val updated = sess.filledSlots.toMutableMap()
        updated[req.slot] = req.answerPayload
        sess.filledSlots = updated
        sess.turnCount++

        val hasMin = "event" in updated && "emotion" in updated
        if (sess.turnCount >= sess.turnLimit || (hasMin && sess.turnCount >= 4)) {
            sess.status = "finished"
        }
        sessionRepo.save(sess)
        return AnswerRes(true, sess.turnCount, sess.status)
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

        // 개인정보 설정 확인 — server_store_raw_diary = false면 slots 마스킹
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

        // server_store_raw_diary = false면 content 저장 안 함 (최소 메타만)
        val contentToStore = if (settings?.serverStoreRawDiary == false) "" else aiRes.content

        val entry = diaryRepo.save(DiaryEntry(
            userId         = userId,
            sessionId      = sess.sessionId,
            title          = aiRes.title,
            content        = contentToStore,
            highlights     = aiRes.highlights,
            challenges     = aiRes.challenges,
            tomorrowAction = aiRes.tomorrowAction,
            tags           = aiRes.tags.toTypedArray(),
            moodVector     = aiRes.moodVector,
            modelVersion   = aiRes.modelVersion,
        ))

        sess.status = "generated"
        sessionRepo.save(sess)

        // 임베딩 비동기 생성 (fire-and-forget)
        triggerEmbedAsync(entry.entryId.toString(), aiRes.content, aiRes.tags)

        return mapOf("entry_id" to entry.entryId.toString(), "diary" to aiRes)
    }

    @Async
    fun triggerEmbedAsync(entryId: String, content: String, tags: List<String>) {
        aiClient.embedEntry(AiEmbedReq(entryId, content, tags))
    }

    // ── 고정 폴백 질문 (AI 장애 시) ─────────────────────────────────────────
    private fun fallbackQuestion(slot: String) = AiCheckinNextRes(
        type      = "next_question",
        slot      = slot,
        question  = FALLBACK_MAP[slot] ?: "오늘 하루 어땠나요?",
        inputType = if (slot == "emotion") "choice+scale" else "text",
        choices   = if (slot == "emotion") listOf("기쁨","만족","평온","불안","짜증","슬픔","무기력","뿌듯","설렘","기타") else null,
        scale     = if (slot == "emotion") mapOf("min" to 0, "max" to 5) else null,
        reason    = null,
        modelVersion = "fallback-v1",
    )

    private val FALLBACK_MAP = mapOf(
        "event"      to "오늘 가장 기억에 남는 일을 짧게 알려줘.",
        "emotion"    to "그때 어떤 감정이었어? 강도도 알려줘.",
        "cause"      to "그 감정이 생긴 이유가 뭐였을까?",
        "highlight"  to "오늘 중 가장 좋았던 순간은?",
        "challenge"  to "오늘 힘들었던 점이 있었어?",
        "tomorrow"   to "내일 하고 싶은 일이 있어? 얼마나 시간 낼 수 있어?",
        "reflection" to "오늘 하루를 한마디로 표현하면?",
    )

    private fun maskSensitive(slots: Map<String, Any>): Map<String, Any> =
        slots.mapValues { (k, v) ->
            if (k == "event" || k == "reflection") mapOf("text" to "[마스킹됨]")
            else v
        }
}
