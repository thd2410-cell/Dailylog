package com.dailylog.data.remote.api

import com.dailylog.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/register")         suspend fun register(@Body req: RegisterReq): ApiEnvelope<RegisterRes>
    @POST("auth/login")            suspend fun login(@Body req: LoginReq): ApiEnvelope<LoginRes>
    @GET("auth/profile")           suspend fun getProfile(): ApiEnvelope<ProfileRes>
    @PUT("auth/profile")           suspend fun updateProfile(@Body req: ProfileUpdateReq): ApiEnvelope<Map<String, Boolean>>
    @PUT("auth/change-password")   suspend fun changePassword(@Body req: ChangePasswordReq): ApiEnvelope<Map<String, Boolean>>
    @POST("auth/onboarding")       suspend fun onboarding(@Body req: OnboardingReq): ApiEnvelope<Map<String, Boolean>>
    @POST("auth/logout")           suspend fun logout(@Body req: Map<String, String> = emptyMap()): ApiEnvelope<Map<String, Boolean>>
    @DELETE("auth/account")        suspend fun deleteAccount(): ApiEnvelope<Map<String, Boolean>>

    // Checkin
    @POST("checkin/start")          suspend fun checkinStart(@Body req: StartCheckinReq): ApiEnvelope<CheckinStartPayload>
    @GET("checkin/next")            suspend fun checkinNext(@Query("session_id") sessionId: Int): ApiEnvelope<CheckinNextPayload>
    @POST("checkin/answer")         suspend fun checkinAnswer(@Body req: CheckinAnswerRequest): ApiEnvelope<CheckinAnswerPayload>
    @POST("checkin/finish")         suspend fun checkinFinish(@Body req: FinishReq): ApiEnvelope<CheckinFinishPayload>
    @GET("checkin/yesterday-todos") suspend fun yesterdayTodos(): ApiEnvelope<YesterdayTodosRes>

    // Diary
    @GET("diary/entry/today")                   suspend fun diaryToday(): ApiEnvelope<DiaryEntryRes>
    @GET("diary/entries/{entryId}")             suspend fun diaryById(@Path("entryId") id: String): ApiEnvelope<DiaryEntryRes>
    @PUT("diary/entries/{entryId}")             suspend fun editDiary(@Path("entryId") id: String, @Body req: DiaryEditReq): ApiEnvelope<DiaryEntryRes>
    @POST("diary/entries/{entryId}/archive")    suspend fun archiveDiary(@Path("entryId") id: String): ApiEnvelope<Map<String, Boolean>>
    @DELETE("diary/entries/{entryId}/archive")  suspend fun unarchiveDiary(@Path("entryId") id: String): ApiEnvelope<Map<String, Boolean>>
    @GET("diary/entries/{entryId}/photos")      suspend fun getPhotos(@Path("entryId") id: String): ApiEnvelope<List<DiaryPhotoRes>>
    @Multipart
    @POST("diary/entries/{entryId}/photos")
    suspend fun uploadPhoto(
        @Path("entryId") id: String,
        @Part file: MultipartBody.Part,
        @Query("sortOrder") sortOrder: Int = 0,
        @Query("rotation")  rotation: Int = 0,
    ): ApiEnvelope<DiaryPhotoRes>
    @DELETE("diary/entries/{entryId}/photos/{photoId}")
    suspend fun deletePhoto(@Path("entryId") entryId: String, @Path("photoId") photoId: String): ApiEnvelope<Map<String, Boolean>>

    // Feedback
    @GET("feedback/today")     suspend fun feedbackToday(): ApiEnvelope<FeedbackRes>
    @POST("feedback/rate")     suspend fun feedbackRate(@Body req: RateReq): ApiEnvelope<Map<String, Boolean>>
    @POST("feedback/complete") suspend fun feedbackComplete(@Body req: CompleteReq): ApiEnvelope<Map<String, Boolean>>

    // Insight graph (6축 웰니스)
    @GET("insight/graph")      suspend fun insightGraph(@Query("range") range: String = "week"): ApiEnvelope<InsightGraphRes>

    // Events (오프라인 큐 — 서버는 항상 {inserted:0, skipped:N} 반환)
    @POST("events/bulk")       suspend fun eventsBulk(@Body req: BulkEventsReq): ApiEnvelope<BulkEventsRes>

    // Calendar
    @GET("calendar")           suspend fun calendarMonth(@Query("month") month: String): ApiEnvelope<List<CalendarItem>>
    @GET("calendar/day")       suspend fun calendarDay(@Query("date") date: String): ApiEnvelope<CalendarDayRes>

    // Todo items (캘린더 이벤트 대체)
    @GET("calendar/events")    suspend fun calendarEvents(@Query("date") date: String? = null, @Query("from") from: String? = null, @Query("to") to: String? = null): ApiEnvelope<List<CalendarEventRes>>
    @POST("calendar/events")   suspend fun createCalendarEvent(@Body req: CalendarEventReq): ApiEnvelope<CalendarEventRes>
    @PUT("calendar/events/{eventId}") suspend fun updateCalendarEvent(@Path("eventId") id: String, @Body req: CalendarEventReq): ApiEnvelope<CalendarEventRes>
    @DELETE("calendar/events/{eventId}") suspend fun deleteCalendarEvent(@Path("eventId") id: String): ApiEnvelope<Map<String, Boolean>>
}
