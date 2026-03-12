package com.dailylog.data.remote.dto

// ── Auth ──────────────────────────────────────────────────────────────────────
data class RegisterReq(
    val username: String,
    val password: String,
    val passwordConfirm: String,
    val name: String,
    val email: String,
    val birthday: String? = null,
    val gender: String? = null,
    val job: String? = null,
    val region: String? = null,
    val ageGroup: String,
    val locale: String = "ko-KR",
    val privacyConsented: Boolean = false,
    val nickname: String? = null,
)
data class RegisterRes(val userId: String, val token: String, val email: String, val nickname: String)

data class LoginReq(val username: String, val password: String)
data class LoginRes(
    val token: String,
    val userId: String,
    val email: String,
    val nickname: String,
    val ageGroup: String,
    val onboardingDone: Boolean = false,
)

data class ProfileRes(
    val userId: String,
    val email: String?,
    val nickname: String?,
    val username: String? = null,
    val name: String? = null,
    val ageGroup: String,
    val gender: String?,
    val locale: String,
    val birthday: String? = null,
    val job: String? = null,
    val region: String? = null,
    val createdAt: String,
    val onboardingDone: Boolean = false,
    val purposes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
)
data class ProfileUpdateReq(
    val nickname: String? = null,
    val ageGroup: String? = null,
    val gender: String? = null,
    val locale: String? = null,
    val name: String? = null,
    val job: String? = null,
    val region: String? = null,
)
data class ChangePasswordReq(val currentPassword: String, val newPassword: String)
data class ForgotPasswordReq(val email: String)
data class ForgotPasswordRes(val message: String, val resetToken: String?)
data class ResetPasswordReq(val token: String, val newPassword: String)

// us-f-003: 온보딩
data class OnboardingReq(val purposes: List<String>, val interests: List<String>)

// us-f-005: FCM 토큰
data class FcmTokenReq(val token: String, val deviceId: String? = null)

// ── Checkin ───────────────────────────────────────────────────────────────────
data class StartCheckinReq(val dateLocal: String, val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)
data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String, val filledCount: Int = 0)
data class FinishReq(val sessionId: String, val ragSnippets: List<String> = emptyList(), val stylePrefs: Map<String, String> = mapOf("tone" to "warm"))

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

// ci-f-001: 전날 성과 체크
data class YesterdayTodosRes(
    val date: String,
    val tomorrowAction: Map<String, Any>,
    val alreadyRated: Boolean,
)
data class YesterdayRatingReq(val rating: Int, val comment: String? = null)

// ── Diary ─────────────────────────────────────────────────────────────────────
data class DiaryData(
    val title: String,
    val content: String,
    val tags: List<String>,
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val tomorrowAction: Map<String, Any>,
    val highlights: List<String>,
    val challenges: List<String>,
    val modelVersion: String,
)
data class FinishRes(val entryId: String, val diary: DiaryData)

// di-f-002: 사진
data class DiaryPhotoRes(
    val photoId: String,
    val url: String,
    val sortOrder: Int,
    val metadata: Map<String, Any>,
    val createdAt: String,
)

data class DiaryEntryRes(
    val entryId: String,
    val title: String,
    val content: String,
    val tags: List<String>,
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val highlights: List<String>,
    val challenges: List<String>,
    val tomorrowAction: Map<String, Any>,
    val isArchived: Boolean = false,
    val photos: List<DiaryPhotoRes> = emptyList(),
    val createdAt: String,
    val updatedAt: String = "",
)

// di-f-003: 일기 수정
data class DiaryEditReq(
    val title: String? = null,
    val content: String? = null,
    val highlights: List<String>? = null,
    val challenges: List<String>? = null,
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
    val itemId: String,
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
    // 하위 호환
    val vitality: Double = 0.5,
    val satisfaction: Double = 0.5,
)
data class InsightGraphRes(
    val range: String,
    val points: List<InsightGraphPoint>,
    val count: Int,
)

// ── Calendar ──────────────────────────────────────────────────────────────────
data class CalendarItem(
    val date: String,
    val entryId: String,
    val title: String,
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val wellnessMetrics: Map<String, Double> = emptyMap(),
)

data class CalendarDayRes(
    val date: String,
    val diaries: List<DiaryEntryRes>,
    val events: List<CalendarEventRes>,
)

data class CalendarEventRes(
    val eventId: String,
    val dateLocal: String,
    val title: String,
    val description: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val source: String = "manual",
    val entryId: String = "",
    val createdAt: String,
    val updatedAt: String,
)

data class CalendarEventReq(
    val dateLocal: String,
    val title: String,
    val description: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
)

// ── Events ────────────────────────────────────────────────────────────────────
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
