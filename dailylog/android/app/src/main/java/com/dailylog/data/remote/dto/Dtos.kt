package com.dailylog.data.remote.dto

// ── Auth ──────────────────────────────────────────────────────────────────────
data class RegisterReq(
    val email: String,
    val password: String,
    val nickname: String,
    val ageGroup: String,
    val gender: String? = null,
    val locale: String = "ko-KR",
)
data class RegisterRes(val userId: String, val token: String, val email: String, val nickname: String)

data class LoginReq(val email: String, val password: String)
data class LoginRes(val token: String, val userId: String, val email: String, val nickname: String, val ageGroup: String)

data class ProfileRes(
    val userId: String,
    val email: String?,
    val nickname: String?,
    val ageGroup: String,
    val gender: String?,
    val locale: String,
    val createdAt: String,
)
data class ProfileUpdateReq(
    val nickname: String? = null,
    val ageGroup: String? = null,
    val gender: String? = null,
    val locale: String? = null,
)
data class ChangePasswordReq(val currentPassword: String, val newPassword: String)
data class ForgotPasswordReq(val email: String)
data class ForgotPasswordRes(val message: String, val resetToken: String?)
data class ResetPasswordReq(val token: String, val newPassword: String)

// ── Checkin ───────────────────────────────────────────────────────────────────
data class StartCheckinReq(val dateLocal: String, val mode: String = "default")
data class StartCheckinRes(val sessionId: String, val status: String, val turnCount: Int, val turnLimit: Int)
data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)
data class AnswerRes(val ok: Boolean, val turnCount: Int, val status: String)
data class FinishReq(val sessionId: String, val ragSnippets: List<String> = emptyList(), val stylePrefs: Map<String, String> = mapOf("tone" to "warm"))

data class NextQuestionRes(
    val type: String,           // "next_question" | "finish"
    val slot: String?,
    val question: String?,
    val inputType: String?,     // "text" | "choice+scale"
    val choices: List<String>?,
    val scale: Map<String, Int>?,
    val reason: String?,
    val modelVersion: String?,
)

// ── Diary ─────────────────────────────────────────────────────────────────────
data class DiaryData(
    val title: String,
    val content: String,
    val tags: List<String>,
    val moodVector: Map<String, Double>,
    val tomorrowAction: Map<String, Any>,
    val highlights: List<String>,
    val challenges: List<String>,
    val modelVersion: String,
)
data class FinishRes(val entryId: String, val diary: DiaryData)

data class DiaryEntryRes(
    val entryId: String,
    val title: String,
    val content: String,
    val tags: List<String>,
    val moodVector: Map<String, Double>,
    val highlights: List<String>,
    val challenges: List<String>,
    val tomorrowAction: Map<String, Any>,
    val createdAt: String,
)

// ── Feedback ──────────────────────────────────────────────────────────────────
data class InsightData(
    val metric: String = "",
    val percentile: Int = 50,
    val sampleN: Int = 0,
    val statement: String = "",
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
)

data class FeedbackRes(
    val insight: InsightData,
    val recommendations: List<RecItem>,
    val recId: String,
    val exploration: Map<String, Any> = emptyMap(),
    val modelVersion: String = "",
)

data class RateReq(val recId: String, val itemId: String, val rating: Int)
data class CompleteReq(val itemId: String, val moodAfter: Map<String, Double>? = null)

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

// ── Calendar ──────────────────────────────────────────────────────────────────
data class CalendarItem(
    val date: String,
    val entryId: String,
    val title: String,
    val moodVector: Map<String, Double>,
)
