package com.dailylog.checkin.application

import com.dailylog.checkin.domain.model.ConversationMessage
import com.dailylog.checkin.domain.model.ConversationSession
import com.dailylog.checkin.domain.repository.ConversationMessageRepository
import com.dailylog.checkin.domain.repository.ConversationSessionRepository
import com.dailylog.diary.domain.model.Diary
import com.dailylog.diary.domain.model.TodoItem
import com.dailylog.diary.domain.repository.DiaryRepository
import com.dailylog.diary.domain.repository.TodoItemRepository
import com.dailylog.recommendation.domain.model.DailyInsight
import com.dailylog.recommendation.domain.repository.DailyInsightRepository
import com.dailylog.infrastructure.ai.AiCheckinNextReq
import com.dailylog.infrastructure.ai.AiCheckinNextRes
import com.dailylog.infrastructure.ai.AiDiaryGenerateReq
import com.dailylog.infrastructure.ai.AiServerClient
import com.dailylog.infrastructure.observability.ApiMetrics
import com.dailylog.infrastructure.ratelimit.RateLimitKey
import com.dailylog.infrastructure.ratelimit.RateLimitService
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class StartCheckinCommand(val userId: UUID, val dateLocal: String, val mode: String)
data class StartCheckinResult(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)

data class NextCheckinQuery(val userId: UUID, val sessionId: String)

data class AnswerCheckinCommand(
    val userId: UUID,
    val sessionId: String,
    val slot: String,
    val questionText: String,
    val answerPayload: Map<String, Any>,
)

data class AnswerCheckinResult(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int)

data class FinishCheckinCommand(
    val userId: UUID,
    val sessionId: String,
    val ragSnippets: List<String>,
    val stylePrefs: Map<String, String>,
)

@Service
class CheckinFacade(
    private val sessionRepo: ConversationSessionRepository,
    private val messageRepo: ConversationMessageRepository,
    private val diaryRepo: DiaryRepository,
    private val todoRepo: TodoItemRepository,
    private val insightRepo: DailyInsightRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
    private val embeddingService: CheckinDiaryEmbeddingService,
) {
    private val slots = listOf("event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection")
    private val minFilledForDiary = 5
    private val turnLimit = 7

    fun start(command: StartCheckinCommand): StartCheckinResult {
        val date = LocalDate.parse(command.dateLocal)
        val existing = sessionRepo.findByUserIdAndSessionDate(command.userId, date)
        if (existing != null) {
            val turnCount = (messageRepo.countBySessionId(existing.sessionId) / 2).toInt()
            val status = when {
                existing.isCompleted && diaryRepo.findByUserIdAndSessionId(command.userId, existing.sessionId) != null -> "generated"
                existing.isCompleted -> "finished"
                else -> "active"
            }
            return StartCheckinResult(existing.sessionId.toString(), status, turnCount, turnLimit)
        }

        val session = sessionRepo.save(ConversationSession(userId = command.userId, sessionDate = date))
        return StartCheckinResult(session.sessionId.toString(), "active", 0, turnLimit)
    }

    fun next(query: NextCheckinQuery): AiCheckinNextRes {
        val sessionIdLong = query.sessionId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")

        val rateLimit = rateLimitService.check(query.userId, RateLimitKey.CHECKIN_QUESTION)
        if (!rateLimit.allowed) {
            metrics.recordRateLimit(query.userId.toString(), "checkin_question")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "daily question limit exceeded")
        }

        val session = sessionRepo.findById(sessionIdLong)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "session not found") }
        ensureSessionOwner(session, query.userId)

        if (session.isCompleted) {
            return AiCheckinNextRes("finish", null, null, null, null, null, null, "session_done")
        }

        val messages = messageRepo.findBySessionIdOrderByCreatedAt(sessionIdLong)
        val turnCount = (messages.size / 2).coerceAtLeast(0)
        val missingSlots = slots.filter { it !in session.slotStatusJson.keys }
        val history = messages.map { mapOf("role" to it.role, "content" to it.content) }

        val aiReq = AiCheckinNextReq(
            userKey = query.userId.toString(),
            sessionId = sessionIdLong.toString(),
            dateLocal = session.sessionDate.toString(),
            state = mapOf(
                "filled_slots" to session.slotStatusJson,
                "missing_slots" to missingSlots,
                "turn_count" to turnCount,
                "turn_limit" to turnLimit,
            ),
            conversationHistory = history,
        )

        return try {
            aiClient.checkinNext(aiReq)
        } catch (_: Exception) {
            fallbackQuestion(missingSlots.firstOrNull() ?: "reflection")
        }
    }

    fun answer(command: AnswerCheckinCommand): AnswerCheckinResult {
        val sessionIdLong = command.sessionId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")
        val session = sessionRepo.findById(sessionIdLong)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureSessionOwner(session, command.userId)

        messageRepo.save(
            ConversationMessage(
                sessionId = sessionIdLong,
                role = "assistant",
                content = command.questionText,
            ),
        )
        val answerText = command.answerPayload["text"]?.toString()
            ?: command.answerPayload.values.firstOrNull()?.toString()
            ?: ""
        messageRepo.save(ConversationMessage(sessionId = sessionIdLong, role = "user", content = answerText))

        val updatedSlots = session.slotStatusJson.toMutableMap()
        updatedSlots[command.slot] = command.answerPayload
        session.slotStatusJson = updatedSlots
        session.updatedAt = OffsetDateTime.now()

        val turnCount = (messageRepo.countBySessionId(sessionIdLong) / 2).toInt()
        if (turnCount >= turnLimit || updatedSlots.size >= slots.size) {
            session.isCompleted = true
        }
        sessionRepo.save(session)

        return AnswerCheckinResult(
            ok = true,
            turnCount = turnCount,
            status = if (session.isCompleted) "finished" else "active",
            filledCount = updatedSlots.size,
        )
    }

    @Transactional
    fun finish(command: FinishCheckinCommand): Map<String, Any> {
        val sessionIdLong = command.sessionId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid sessionId")

        val rateLimit = rateLimitService.check(command.userId, RateLimitKey.DIARY_GENERATE)
        if (!rateLimit.allowed) {
            metrics.recordRateLimit(command.userId.toString(), "diary_generate")
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "daily diary generation limit exceeded")
        }

        val session = sessionRepo.findById(sessionIdLong)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureSessionOwner(session, command.userId)

        val existingDiary = diaryRepo.findByUserIdAndSessionId(command.userId, sessionIdLong)
        if (existingDiary != null) {
            return buildExistingDiaryResponse(command.userId, sessionIdLong, existingDiary)
        }

        if (session.slotStatusJson.size < minFilledForDiary) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "need_more_slots")
        }

        val aiReq = AiDiaryGenerateReq(
            userKey = command.userId.toString(),
            sessionId = sessionIdLong.toString(),
            slots = session.slotStatusJson,
            ragSnippets = command.ragSnippets,
            stylePrefs = command.stylePrefs,
        )

        val aiRes = try {
            aiClient.diaryGenerate(aiReq)
        } catch (_: Exception) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "diary generation failed")
        }

        val diary = diaryRepo.save(
            Diary(
                sessionId = sessionIdLong,
                userId = command.userId,
                title = aiRes.title,
                body = aiRes.content,
                tags = aiRes.tags,
                highlights = aiRes.highlights,
                challenges = aiRes.challenges,
            ),
        )

        session.isCompleted = true
        session.updatedAt = OffsetDateTime.now()
        sessionRepo.save(session)

        val wellness = aiRes.wellnessMetrics.ifEmpty {
            mapOf(
                "stability" to 0.5,
                "achievement" to 0.5,
                "energy" to 0.5,
                "connection" to 0.5,
                "joy" to 0.5,
                "ease" to 0.5,
            )
        }
        val selectedAxis = wellness.minByOrNull { it.value }?.key ?: "stability"

        insightRepo.save(
            DailyInsight(
                sessionId = sessionIdLong,
                userId = command.userId,
                ekmanEmotions = aiRes.ekmanEmotions,
                wellnessScores = wellness,
                selectedAxis = selectedAxis,
            ),
        )

        val hasSchedule = aiRes.tomorrowAction["has_schedule"] as? Boolean ?: false
        if (hasSchedule) {
            val text = aiRes.tomorrowAction["text"]?.toString() ?: ""
            if (text.isNotBlank()) {
                todoRepo.save(
                    TodoItem(
                        userId = command.userId,
                        sessionId = sessionIdLong,
                        content = text.take(255),
                        dueDate = OffsetDateTime.now().plusDays(1),
                    ),
                )
            }
        }

        embeddingService.trigger(diary.diaryId.toString(), aiRes.content, aiRes.tags)

        return mapOf(
            "entry_id" to diary.diaryId.toString(),
            "diary" to aiRes,
        )
    }

    fun yesterdayTodos(userId: UUID): Map<String, Any> {
        val yesterday = LocalDate.now().minusDays(1)
        val session = sessionRepo.findByUserIdAndSessionDate(userId, yesterday)
        val todos = if (session != null) {
            todoRepo.findByUserIdAndSessionId(userId, session.sessionId)
        } else {
            emptyList()
        }

        return mapOf(
            "date" to yesterday.toString(),
            "todos" to todos.map {
                mapOf(
                    "todo_id" to it.todoId.toString(),
                    "content" to it.content,
                    "due_date" to (it.dueDate?.toString() ?: ""),
                )
            },
        )
    }

    private fun ensureSessionOwner(session: ConversationSession, userId: UUID) {
        if (session.userId != userId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
    }

    private fun buildExistingDiaryResponse(userId: UUID, sessionId: Long, diary: Diary): Map<String, Any> {
        val insight = insightRepo.findByUserIdAndSessionId(userId, sessionId)
        return mapOf(
            "entry_id" to diary.diaryId.toString(),
            "diary" to mapOf(
                "title" to diary.title,
                "content" to (diary.body ?: ""),
                "tags" to diary.tags,
                "highlights" to diary.highlights,
                "challenges" to diary.challenges,
                "ekman_emotions" to (insight?.ekmanEmotions ?: emptyMap<String, Double>()),
                "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
                "tomorrow_action" to emptyMap<String, Any>(),
                "mood_vector" to emptyMap<String, Double>(),
                "model_version" to "diary-v2",
            ),
        )
    }

    private fun fallbackQuestion(slot: String) = AiCheckinNextRes(
        type = "next_question",
        slot = slot,
        question = fallbackMap[slot] ?: "How would you describe your day in one sentence?",
        inputType = if (slot == "emotion") "choice+scale" else "text",
        choices = if (slot == "emotion") {
            listOf("joy", "satisfaction", "calm", "anxiety", "fatigue", "sadness", "lethargy", "pressure", "excitement", "other")
        } else {
            null
        },
        scale = if (slot == "emotion") mapOf("min" to 0, "max" to 5) else null,
        reason = null,
        modelVersion = "fallback-v1",
    )

    private val fallbackMap = mapOf(
        "event" to "Tell me the most memorable moment from today.",
        "emotion" to "What emotion did you feel then, and how strong was it?",
        "cause" to "What do you think caused that emotion?",
        "highlight" to "What was the best part of today?",
        "challenge" to "What felt difficult today?",
        "tomorrow" to "Is there anything you want to do tomorrow?",
        "reflection" to "How would you describe your day in one sentence?",
    )
}

