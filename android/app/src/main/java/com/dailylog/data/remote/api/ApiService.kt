package com.dailylog.data.remote.api

import com.dailylog.data.remote.dto.*
import com.fasterxml.jackson.databind.JsonNode
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/register")         suspend fun register(@Body req: RegisterReq): ApiEnvelope<JsonNode>
    @POST("auth/login")            suspend fun login(@Body req: LoginReq): ApiEnvelope<JsonNode>
    @POST("auth/reissue")          suspend fun reissue(@Body req: ReissueReq): ApiEnvelope<JsonNode>
    @GET("auth/profile")           suspend fun getProfile(): ApiEnvelope<JsonNode>
    @PUT("auth/profile")           suspend fun updateProfile(@Body req: ProfileUpdateReq): ApiEnvelope<Map<String, Boolean>>
    @PUT("auth/change-password")   suspend fun changePassword(@Body req: ChangePasswordReq): ApiEnvelope<Map<String, Boolean>>
    @POST("auth/onboarding")       suspend fun onboarding(@Body req: OnboardingReq): ApiEnvelope<Map<String, Boolean>>
    @POST("auth/logout")           suspend fun logout(@Body req: Map<String, String> = emptyMap()): ApiEnvelope<Map<String, Boolean>>
    @DELETE("auth/account")        suspend fun deleteAccount(): ApiEnvelope<Map<String, Boolean>>

    // Checkin
    @POST("checkin/start")          suspend fun checkinStart(@Body req: StartCheckinReq): ApiEnvelope<JsonNode>
    @GET("checkin/next")            suspend fun checkinNext(@Query("session_id") sessionId: String): ApiEnvelope<JsonNode>
    @POST("checkin/answer")         suspend fun checkinAnswer(@Body req: CheckinAnswerRequest): ApiEnvelope<JsonNode>
    @POST("checkin/finish")         suspend fun checkinFinish(@Body req: FinishReq): ApiEnvelope<JsonNode>

    // Diary
    @GET("diary/entry/today")                   suspend fun diaryToday(): ApiEnvelope<JsonNode>
    @GET("diary/entries/{entry_id}")            suspend fun diaryById(@Path("entry_id") id: String): ApiEnvelope<JsonNode>
    @PUT("diary/entries/{entry_id}")            suspend fun editDiary(@Path("entry_id") id: String, @Body req: DiaryEditReq): ApiEnvelope<JsonNode>
    @GET("diary/entries/{entry_id}/photos")     suspend fun getPhotos(@Path("entry_id") id: String): ApiEnvelope<JsonNode>
    @Multipart
    @POST("diary/entries/{entry_id}/photos")
    suspend fun uploadPhoto(
        @Path("entry_id") id: String,
        @Part file: MultipartBody.Part,
    ): ApiEnvelope<JsonNode>
    @DELETE("diary/entries/{entry_id}/photos/{photo_id}")
    suspend fun deletePhoto(@Path("entry_id") entryId: String, @Path("photo_id") photoId: String): ApiEnvelope<Map<String, Boolean>>

    // Feedback
    @GET("feedback/today")     suspend fun feedbackToday(): ApiEnvelope<JsonNode>
    @GET("feedback/pending")   suspend fun feedbackPending(): ApiEnvelope<JsonNode>
    @POST("feedback/rate")     suspend fun feedbackRate(@Body req: RateReq): ApiEnvelope<Map<String, Boolean>>

    // Insight graph (6축 웰니스)
    @GET("insight/graph")      suspend fun insightGraph(@Query("range") range: String = "week"): ApiEnvelope<JsonNode>

    // Events (오프라인 큐 — 서버는 항상 {inserted:0, skipped:N} 반환)
    @POST("events/bulk")       suspend fun eventsBulk(@Body req: BulkEventsReq): ApiEnvelope<BulkEventsRes>

    // Calendar
    @GET("calendar")           suspend fun calendarMonth(@Query("month") month: String): ApiEnvelope<JsonNode>
    @GET("calendar/day")       suspend fun calendarDay(@Query("date") date: String): ApiEnvelope<JsonNode>
}
