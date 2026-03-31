package com.dailylog.data.remote.dto

import com.fasterxml.jackson.annotation.JsonProperty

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

// Auth
data class RegisterReq(
    val username: String,
    val email: String,
    val password: String,
    val nickname: String? = null,
    @param:JsonProperty("birth_date")
    val birthDate: String? = null,
    val gender: String = "OTHER",
    val job: String? = null,
    val region: String? = null,
)

data class RegisterRes(
    @param:JsonProperty("user_id")
    val userId: String,
    val username: String = "",
    @param:JsonProperty("access_token")
    val accessToken: String = "",
    @param:JsonProperty("refresh_token")
    val refreshToken: String? = null,
    val nickname: String = "",
)

data class LoginReq(val username: String, val password: String)

data class LoginRes(
    @param:JsonProperty("access_token")
    val accessToken: String,
    @param:JsonProperty("refresh_token")
    val refreshToken: String? = null,
    @param:JsonProperty("user_id")
    val userId: String,
    val nickname: String = "",
    @param:JsonProperty("onboarding_done")
    val onboardingDone: Boolean = false,
)

data class ReissueReq(
    @param:JsonProperty("refresh_token")
    val refreshToken: String,
)

data class ReissueRes(
    @param:JsonProperty("access_token")
    val accessToken: String,
    @param:JsonProperty("refresh_token")
    val refreshToken: String? = null,
)

data class CommonCodeRes(
    @param:JsonProperty("code_id")
    val codeId: String = "",
    @param:JsonProperty("group_code")
    val groupCode: String = "",
    @param:JsonProperty("code_name")
    val codeName: String = "",
    @param:JsonProperty("sort_order")
    val sortOrder: Int? = null,
    @param:JsonProperty("is_use")
    val isUse: Boolean? = null,
)

data class ProfileRes(
    @param:JsonProperty("user_id")
    val userId: String,
    val email: String = "",
    val username: String,
    val nickname: String,
    val gender: String = "OTHER",
    @param:JsonProperty("birth_date")
    val birthDate: String? = null,
    val job: String? = null,
    val region: String? = null,
    @param:JsonProperty("created_at")
    val createdAt: String = "",
    val purposes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
)

data class ProfileUpdateReq(
    val nickname: String? = null,
    val gender: String? = null,
    val job: String? = null,
    val region: String? = null,
)

data class ChangePasswordReq(val currentPassword: String, val newPassword: String)

data class OnboardingReq(
    @param:JsonProperty("purpose_code_ids")
    val purposeCodeIds: List<String>,
    @param:JsonProperty("interest_code_ids")
    val interestCodeIds: List<String>,
)

// Checkin
data class StartCheckinReq(
    @param:JsonProperty("date_local")
    val dateLocal: String,
    @param:JsonProperty("force_new")
    val forceNew: Boolean? = null,
)
data class StartCheckinRes(
    @param:JsonProperty("session_id")
    val sessionId: String,
    @param:JsonProperty("entry_id")
    val entryId: String? = null,
    @param:JsonProperty("session_date")
    val sessionDate: String? = null,
    val status: String,
    @param:JsonProperty("turn_count")
    val turnCount: Int,
    @param:JsonProperty("turn_limit")
    val turnLimit: Int,
)
data class AnswerReq(
    @param:JsonProperty("session_id")
    val sessionId: String,
    val slot: String,
    @param:JsonProperty("question_text")
    val questionText: String,
    @param:JsonProperty("answer_payload")
    val answerPayload: Map<String, Any>,
)
data class AnswerRes(
    val ok: Boolean,
    @param:JsonProperty("turn_count")
    val turnCount: Int,
    val status: String,
    @param:JsonProperty("filled_count")
    val filledCount: Int = 0,
)
data class FinishReq(
    @param:JsonProperty("session_id")
    val sessionId: String
)

data class NextQuestionRes(
    val type: String,
    val slot: String?,
    val question: String?,
    @param:JsonProperty("input_type")
    val inputType: String?,
    val choices: List<String>?,
    val scale: Map<String, Int>?,
    val reason: String?,
    @param:JsonProperty("model_version")
    val modelVersion: String?,
)

data class CheckinStartPayload(
    @param:JsonProperty("session_id")
    val sessionId: String,
    @param:JsonProperty("entry_id")
    val entryId: String? = null,
    @param:JsonProperty("session_date")
    val sessionDate: String? = null,
    val status: String,
    @param:JsonProperty("turn_count")
    val turnCount: Int,
    @param:JsonProperty("turn_limit")
    val turnLimit: Int,
)

data class CheckinAnswerRequest(
    @param:JsonProperty("session_id")
    val sessionId: String,
    val slot: String,
    val content: String,
)

data class CheckinAnswerPayload(
    val ok: Boolean = true,
    @param:JsonProperty("turn_count")
    val turnCount: Int = 0,
    val status: String = "active",
    @param:JsonProperty("filled_count")
    val filledCount: Int = 0,
    @param:JsonProperty("next_slot")
    val nextSlot: String? = null,
    @param:JsonProperty("slot_status")
    val slotStatus: Map<String, String> = emptyMap(),
)

// Diary
data class DiaryData(
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    @param:JsonProperty("mood_vector")
    val moodVector: Map<String, Double> = emptyMap(),
    @param:JsonProperty("dominant_emotion")
    val dominantEmotion: String = "neutral",
    @param:JsonProperty("ekman_emotions")
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    @param:JsonProperty("wellness_metrics")
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    @param:JsonProperty("tomorrow_action")
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    @param:JsonProperty("model_version")
    val modelVersion: String = "diary-v2",
)

data class TomorrowActionData(
    @param:JsonProperty("schedule_content")
    val scheduleContent: String = "",
    @param:JsonProperty("has_schedule")
    val hasSchedule: Boolean = false,
    @param:JsonProperty("todo_id")
    val todoId: Int? = null,
)

data class FinishRes(
    @param:JsonProperty("entry_id")
    val entryId: String,
    val diary: DiaryData,
    @param:JsonProperty("tomorrow_action")
    val tomorrowAction: TomorrowActionData? = null,
    @param:JsonProperty("activity_recommendation")
    val activity_recommendation: RecommendationSummary? = null,
)

data class RecommendationSummary(
    @param:JsonProperty("rec_id")
    val recId: Int = 0,
    @param:JsonProperty("activity_id")
    val activityId: Int = 0,
    val title: String = "",
    val description: String = "",
    @param:JsonProperty("selected_axis")
    val selectedAxis: String = "",
    @param:JsonProperty("reason_text")
    val reasonText: String = "",
    @param:JsonProperty("recommendation_message")
    val recommendationMessage: String = "",
    @param:JsonProperty("todo_id")
    val todoId: Int? = null,
)

data class DiaryPhotoRes(
    @param:JsonProperty("photo_id")
    val photoId: String = "",
    val url: String = "",
    @param:JsonProperty("image_url")
    val imageUrl: String = "",
    @param:JsonProperty("sort_order")
    val sortOrder: Int = 0,
    @param:JsonProperty("display_order")
    val displayOrder: Int = 0,
    @param:JsonProperty("position_x")
    val positionX: Int = 0,
    @param:JsonProperty("position_y")
    val positionY: Int = 0,
    @param:JsonProperty("uploaded_at")
    val uploadedAt: String = "",
    @param:JsonProperty("created_at")
    val createdAt: String = "",
    @param:JsonProperty("file_size")
    val fileSize: Long = 0,
    val metadata: Map<String, Any> = emptyMap(),
)

data class DiaryPhotoOrderReq(
    @param:JsonProperty("photo_id")
    val photoId: Int,
    @param:JsonProperty("display_order")
    val displayOrder: Int,
    @param:JsonProperty("position_x")
    val positionX: Int = 0,
    @param:JsonProperty("position_y")
    val positionY: Int = 0,
)

data class DiaryEntryRes(
    @param:JsonProperty("entry_id")
    val entryId: String = "",
    val title: String = "",
    val content: String = "",
    val body: String = "",
    val tags: List<String> = emptyList(),
    @param:JsonProperty("mood_vector")
    val moodVector: Map<String, Double> = emptyMap(),
    @param:JsonProperty("dominant_emotion")
    val dominantEmotion: String = "neutral",
    @param:JsonProperty("ekman_emotions")
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    @param:JsonProperty("wellness_metrics")
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    @param:JsonProperty("selected_axis")
    val selectedAxis: String = "",
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    @param:JsonProperty("tomorrow_action")
    val tomorrowAction: Map<String, Any> = emptyMap(),
    @param:JsonProperty("is_archived")
    val isArchived: Boolean = false,
    val photos: List<DiaryPhotoRes> = emptyList(),
    @param:JsonProperty("session_date")
    val sessionDate: String? = null,
    @param:JsonProperty("created_at")
    val createdAt: String = "",
    @param:JsonProperty("updated_at")
    val updatedAt: String = "",
    val activity_recommendation: RecommendationSummary? = null,
)

data class DiaryEditReq(
    val title: String? = null,
    val body: String? = null,
    val photos: List<DiaryPhotoOrderReq> = emptyList(),
)

// Feedback
data class FeedbackRes(
    @param:JsonProperty("rec_id")
    val recId: Int = 0,
    @param:JsonProperty("activity_id")
    val activityId: Int = 0,
    val title: String = "",
    val description: String = "",
    @param:JsonProperty("selected_axis")
    val selectedAxis: String = "",
    @param:JsonProperty("reason_text")
    val reasonText: String = "",
    @param:JsonProperty("recommendation_message")
    val recommendationMessage: String = "",
    val insight: InsightData = InsightData(),
    val recommendations: List<RecItem> = emptyList(),
    @param:JsonProperty("wellness_metrics")
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class PendingFeedbackRes(
    val pending: Boolean = false,
    @param:JsonProperty("yesterday_rec_id")
    val yesterdayRecId: Int? = null,
)

data class InsightData(
    val metric: String = "",
    val percentile: Int = 50,
    @param:JsonProperty("sample_n")
    val sampleN: Int = 0,
    val statement: String = "",
    @param:JsonProperty("wellness_pct")
    val wellnessPct: Map<String, Int> = emptyMap(),
)

data class RecItem(
    @param:JsonProperty("activity_id")
    val activityId: Int = 0,
    val title: String = "",
    val desc: String = "",
    @param:JsonProperty("target_axis")
    val targetAxis: String = "",
    @param:JsonProperty("item_id")
    val itemId: String = "",
    val category: String = "",
    val duration: Int = 15,
)

data class RateReq(
    @param:JsonProperty("rec_id")
    val recId: Int,
    val score: Int,
)

// Insight Graph
data class InsightGraphEntry(
    val date: String,
    @param:JsonProperty("ekman_emotions")
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    @param:JsonProperty("wellness_scores")
    val wellnessScores: Map<String, Double> = emptyMap(),
)

data class InsightGraphRes(
    val entries: List<InsightGraphEntry> = emptyList(),
)

data class InsightGraphPoint(
    val date: String,
    val stability: Double = 0.5,
    val achievement: Double = 0.5,
    val energy: Double = 0.5,
    val connection: Double = 0.5,
    val joy: Double = 0.5,
    val ease: Double = 0.5,
)

fun InsightGraphRes.toPoints(): List<InsightGraphPoint> = entries.map { e ->
    InsightGraphPoint(
        date = e.date,
        stability = e.wellnessScores["stability"] ?: e.wellnessScores["AXIS_EMOTIONAL"] ?: 0.5,
        achievement = e.wellnessScores["achievement"] ?: e.wellnessScores["AXIS_INTELLECTUAL"] ?: 0.5,
        energy = e.wellnessScores["energy"] ?: e.wellnessScores["AXIS_PHYSICAL"] ?: 0.5,
        connection = e.wellnessScores["connection"] ?: e.wellnessScores["AXIS_SOCIAL"] ?: 0.5,
        joy = e.wellnessScores["joy"] ?: e.wellnessScores["AXIS_OCCUPATIONAL"] ?: 0.5,
        ease = e.wellnessScores["ease"] ?: e.wellnessScores["AXIS_SPIRITUAL"] ?: 0.5,
    )
}

// Calendar / TodoItem
data class CalendarItem(
    val date: String,
    @param:JsonProperty("entry_id")
    val entryId: String,
    val title: String,
    @param:JsonProperty("has_diary")
    val hasDiary: Boolean = false,
    @param:JsonProperty("mood_vector")
    val moodVector: Map<String, Double> = emptyMap(),
    @param:JsonProperty("dominant_emotion")
    val dominantEmotion: String = "neutral",
    @param:JsonProperty("wellness_metrics")
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class CalendarMonthRes(
    val days: List<CalendarMonthItemRes> = emptyList(),
)

data class CalendarMonthItemRes(
    val date: String,
    @param:JsonProperty("has_diary")
    val hasDiary: Boolean = false,
    @param:JsonProperty("entry_id")
    val entryId: String = "",
    val title: String? = null,
    @param:JsonProperty("mood_vector")
    val moodVector: Map<String, Double> = emptyMap(),
    @param:JsonProperty("ekman_emotions")
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    @param:JsonProperty("dominant_emotion")
    val dominantEmotion: String? = null,
    @param:JsonProperty("wellness_metrics")
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    @param:JsonProperty("wellness_scores")
    val wellnessScores: Map<String, Double> = emptyMap(),
)

data class CalendarDayRes(
    val date: String,
    val diaries: List<DiaryEntryRes> = emptyList(),
    val events: List<CalendarEventRes> = emptyList(),
)

data class CalendarEventRes(
    @param:JsonProperty("event_id")
    val eventId: String,
    @param:JsonProperty("todo_id")
    val todoId: String = "",
    @param:JsonProperty("date_local")
    val dateLocal: String,
    val title: String,
    val description: String = "",
    @param:JsonProperty("start_time")
    val startTime: String = "",
    @param:JsonProperty("end_time")
    val endTime: String = "",
    val source: String = "manual",
    @param:JsonProperty("entry_id")
    val entryId: String = "",
    @param:JsonProperty("created_at")
    val createdAt: String = "",
    @param:JsonProperty("updated_at")
    val updatedAt: String = "",
    @param:JsonProperty("due_date")
    val dueDate: String = "",
)

data class CalendarEventReq(
    @param:JsonProperty("date_local")
    val dateLocal: String,
    val title: String,
    val description: String? = null,
    @param:JsonProperty("start_time")
    val startTime: String? = null,
    @param:JsonProperty("end_time")
    val endTime: String? = null,
)

// Events
data class EventItem(
    @param:JsonProperty("idempotency_key")
    val idempotencyKey: String,
    val timestamp: String,
    @param:JsonProperty("event_type")
    val eventType: String,
    @param:JsonProperty("item_id")
    val itemId: String? = null,
    @param:JsonProperty("model_version")
    val modelVersion: String? = null,
    val payload: Map<String, Any> = emptyMap(),
)

data class BulkEventsReq(val events: List<EventItem>)

data class BulkEventsRes(
    val inserted: Int,
    val skipped: Int,
)
