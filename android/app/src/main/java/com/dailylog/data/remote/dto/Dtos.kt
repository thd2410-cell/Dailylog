package com.dailylog.data.remote.dto

data class ApiEnvelope<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiError? = null,
)

data class ApiError(
    val code: String = "",
    val message: String = "",
)

fun <T> ApiEnvelope<T>.requireData(): T {
    if (!success) {
        throw IllegalStateException(error?.message?.ifBlank { null } ?: "Request failed")
    }
    return data ?: throw IllegalStateException("Response data is missing")
}

fun ApiEnvelope<*>.requireSuccess() {
    if (!success) {
        throw IllegalStateException(error?.message?.ifBlank { null } ?: "Request failed")
    }
}

// ── Auth ──────────────────────────────────────────────────────────────────────
data class RegisterReq(
    val username: String,
    val password: String,
    val passwordConfirm: String,
    val name: String,
    val nickname: String? = null,
    val birthDate: String? = null,   // "YYYY-MM-DD"
    val gender: String = "OTHER",
    val job: String? = null,
    val region: String? = null,
)
data class RegisterRes(val userId: String, val token: String, val nickname: String)

data class LoginReq(val username: String, val password: String)
data class LoginRes(
    val token: String,
    val userId: String,
    val nickname: String,
    val onboardingDone: Boolean = false,
)

data class ProfileRes(
    val userId: String,
    val username: String,
    val nickname: String,
    val name: String,
    val gender: String = "OTHER",
    val birthDate: String? = null,
    val job: String? = null,
    val region: String? = null,
    val createdAt: String,
    val purposes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
)
data class ProfileUpdateReq(
    val nickname: String? = null,
    val gender: String? = null,
    val name: String? = null,
    val job: String? = null,
    val region: String? = null,
)
data class ChangePasswordReq(val currentPassword: String, val newPassword: String)

// 온보딩
data class OnboardingReq(val purposes: List<String>, val interests: List<String>)

// ── Checkin ───────────────────────────────────────────────────────────────────
data class StartCheckinReq(val dateLocal: String, val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)
data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int = 0)
data class FinishReq(val sessionId: Int, val ragSnippets: List<String> = emptyList(), val stylePrefs: Map<String, String> = mapOf("tone" to "warm"))

data class NextQuestionRes(
    val type: String,
    val slot: String?,
    val question: String?,
    val inputType: String?,
    val choices: List<String>?,
    val scale: Map<String, Int>?,
    val reason: String?,
    val modelVersion: String?,
)

data class CheckinStartPayload(
    val sessionId: Int,
    val sessionDate: String? = null,
    val status: String,
    val turnCount: Int,
    val turnLimit: Int,
)

data class CheckinAnswerRequest(
    val sessionId: Int,
    val slot: String,
    val content: String,
)

data class CheckinNextPayload(
    val question: String?,
    val slot: String?,
)

data class CheckinAnswerPayload(
    val nextSlot: String? = null,
    val slotStatus: Map<String, String> = emptyMap(),
    val filledSlots: Int = 0,
    val sessionCompleted: Boolean = false,
)

data class CheckinExtractedTodoPayload(
    val todoId: Int,
    val content: String,
    val dueDate: String? = null,
    val status: String = "",
)

data class CheckinFinishPayload(
    val diaryId: Int,
    val title: String,
    val body: String,
    val tags: List<String> = emptyList(),
    val extractedTodo: CheckinExtractedTodoPayload? = null,
)

// 전날 할 일
data class TodoItem(
    val todoId: String,
    val content: String,
    val dueDate: String = "",
)
data class YesterdayTodosRes(
    val date: String,
    val todos: List<TodoItem> = emptyList(),
    // 하위 호환
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val alreadyRated: Boolean = false,
)

// ── Diary ─────────────────────────────────────────────────────────────────────
data class DiaryData(
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    val modelVersion: String = "diary-v2",
)
data class FinishRes(val entryId: String, val diary: DiaryData)

// di-f-002: 사진
data class DiaryPhotoRes(
    val photoId: String,
    val url: String,
    val sortOrder: Int = 0,
    val displayOrder: Int = 0,
    val uploadedAt: String = "",
    val createdAt: String = "",
    val fileSize: Long = 0,
    // 하위 호환
    val metadata: Map<String, Any> = emptyMap(),
)

data class DiaryEntryRes(
    val entryId: String,
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val selectedAxis: String = "",
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val isArchived: Boolean = false,
    val photos: List<DiaryPhotoRes> = emptyList(),
    val createdAt: String,
    val updatedAt: String = "",
)

// 일기 수정
data class DiaryEditReq(
    val title: String? = null,
    val body: String? = null,
    val content: String? = null,   // 하위 호환
)

// ── Feedback ──────────────────────────────────────────────────────────────────
data class InsightData(
    val metric: String = "",
    val percentile: Int = 50,
    val sampleN: Int = 0,
    val statement: String = "",
    val wellnessPct: Map<String, Int> = emptyMap(),
)

data class RecItem(
    // 새 스키마
    val activityId: Int = 0,
    val targetAxis: String = "",
    // 하위 호환
    val itemId: String = "",
    val title: String,
    val desc: String = "",
    val category: String = "",
    val duration: Int = 15,
    val place: String = "any",
    val social: String = "solo",
    val moodTarget: String = "",
    val score: Double = 0.0,
    val rank: Int = 0,
    val reasonCode: String = "",
    val strategyHint: String = "",
)

data class FeedbackRes(
    val insight: InsightData,
    val recommendations: List<RecItem>,
    val recId: String,
    val exploration: Map<String, Any> = emptyMap(),
    val modelVersion: String = "",
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class RateReq(val recId: String, val itemId: String, val rating: Int)
data class CompleteReq(val itemId: String, val moodAfter: Map<String, Double>? = null)

// ── Insight Graph (6축 웰니스) ─────────────────────────────────────────────────
data class InsightGraphPoint(
    val date: String,
    val stability: Double = 0.5,
    val achievement: Double = 0.5,
    val energy: Double = 0.5,
    val connection: Double = 0.5,
    val joy: Double = 0.5,
    val ease: Double = 0.5,
    val vitality: Double = 0.5,
    val satisfaction: Double = 0.5,
)
data class InsightGraphRes(
    val range: String,
    val points: List<InsightGraphPoint>,
    val count: Int,
)

// ── Calendar / TodoItem ───────────────────────────────────────────────────────
data class CalendarItem(
    val date: String,
    val entryId: String,
    val title: String,
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class CalendarMonthRes(
    val days: List<CalendarMonthItemRes> = emptyList(),
)

data class CalendarMonthItemRes(
    val date: String,
    val hasDiary: Boolean = false,
    val entryId: String = "",
    val title: String? = null,
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String? = null,
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val wellnessScores: Map<String, Double> = emptyMap(),
)

data class CalendarDayRes(
    val date: String,
    val diaries: List<DiaryEntryRes>,
    val events: List<CalendarEventRes>,
)

// CalendarEvent (하위 호환 — todo_items를 같은 형식으로 반환)
data class CalendarEventRes(
    val eventId: String,
    val todoId: String = "",
    val dateLocal: String,
    val title: String,
    val description: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val source: String = "manual",
    val entryId: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    val dueDate: String = "",
)

data class CalendarEventReq(
    val dateLocal: String,
    val title: String,
    val description: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
)

// ── Events (오프라인 큐 하위 호환) ────────────────────────────────────────────
data class EventItem(
    val idempotencyKey: String,
    val timestamp: String,
    val eventType: String,
    val itemId: String? = null,
    val modelVersion: String? = null,
    val payload: Map<String, Any> = emptyMap(),
)
data class BulkEventsReq(val events: List<EventItem>)
data class BulkEventsRes(val inserted: Int, val skipped: Int)
