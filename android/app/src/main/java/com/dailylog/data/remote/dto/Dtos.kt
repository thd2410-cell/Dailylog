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

// ── Auth ──────────────────────────────────────────────────────────────────────
data class RegisterReq(
    val username: String,
    val email: String,
    val password: String,
    val nickname: String? = null,
    @field:JsonProperty("birth_date")
    val birthDate: String? = null,   // "YYYY-MM-DD"
    val gender: String = "OTHER",
    val job: String? = null,
    val region: String? = null,
)
data class RegisterRes(
    val userId: String,
    val username: String = "",
    val accessToken: String = "",
    val refreshToken: String? = null,
    val nickname: String = "",
)

data class LoginReq(val username: String, val password: String)
data class LoginRes(
    val accessToken: String,
    val refreshToken: String? = null,
    val userId: String,
    val nickname: String = "",
    val onboardingDone: Boolean = false,
)

data class CommonCodeRes(
    val codeId: String = "",
    val groupCode: String = "",
    val codeName: String = "",
    val sortOrder: Int? = null,
    val isUse: Boolean? = null,
)

data class ProfileRes(
    val userId: String,
    val email: String = "",
    val username: String,
    val nickname: String,
    val gender: String = "OTHER",
    val birthDate: String? = null,
    val job: String? = null,
    val region: String? = null,
    val createdAt: String = "",
    val purposes: List<CommonCodeRes> = emptyList(),
    val interests: List<CommonCodeRes> = emptyList(),
)
data class ProfileUpdateReq(
    val nickname: String? = null,
    val gender: String? = null,
    val job: String? = null,
    val region: String? = null,
)
data class ChangePasswordReq(val currentPassword: String, val newPassword: String)

// 온보딩
data class OnboardingReq(val purposeCodeIds: List<String>, val interestCodeIds: List<String>)

// ── Checkin ───────────────────────────────────────────────────────────────────
data class StartCheckinReq(val dateLocal: String)
data class StartCheckinRes(val sessionId: String, val entryId: String? = null, val status: String, val turnCount: Int, val turnLimit: Int)
data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int = 0)
data class FinishReq(val sessionId: String)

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

// BE 응답을 FE DTO로 변환하기 위한 중간 페이로드
data class CheckinStartPayload(
    val sessionId: String,
    val entryId: String? = null,
    val sessionDate: String? = null,
    val status: String,
    val turnCount: Int,
    val turnLimit: Int,
)

data class CheckinAnswerRequest(
    val sessionId: String,
    val slot: String,
    val content: String,
)

data class CheckinAnswerPayload(
    val ok: Boolean = true,
    val turnCount: Int = 0,
    val status: String = "active",
    val filledCount: Int = 0,
    val nextSlot: String? = null,
    val slotStatus: Map<String, String> = emptyMap(),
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
    val imageUrl: String = "",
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
    val body: String = "",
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
data class FeedbackRes(
    val recId: Int = 0,
    val activityId: Int = 0,
    val title: String = "",
    val description: String = "",
    val selectedAxis: String = "",
    val reasonText: String = "",
    // FE 하위 호환 (기존 UI에서 사용)
    val insight: InsightData = InsightData(),
    val recommendations: List<RecItem> = emptyList(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class PendingFeedbackRes(
    val pending: Boolean = false,
    val yesterdayRecId: Int? = null,
)

data class InsightData(
    val metric: String = "",
    val percentile: Int = 50,
    val sampleN: Int = 0,
    val statement: String = "",
    val wellnessPct: Map<String, Int> = emptyMap(),
)

data class RecItem(
    val activityId: Int = 0,
    val title: String = "",
    val desc: String = "",
    val targetAxis: String = "",
    val itemId: String = "",
    val category: String = "",
    val duration: Int = 15,
)

data class RateReq(val recId: Int, val score: Int)

// ── Insight Graph (6축 웰니스) ─────────────────────────────────────────────────
data class InsightGraphEntry(
    val date: String,
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessScores: Map<String, Double> = emptyMap(),
)
data class InsightGraphRes(
    val entries: List<InsightGraphEntry> = emptyList(),
)

// FE UI용 변환 모델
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
    val diaries: List<DiaryEntryRes> = emptyList(),
    val events: List<CalendarEventRes> = emptyList(),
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
data class BulkEventsRes(val inserted: Int, val skipped: Int)
