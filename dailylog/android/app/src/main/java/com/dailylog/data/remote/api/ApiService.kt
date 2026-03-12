package com.dailylog.data.remote.api

import com.dailylog.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/register")         suspend fun register(@Body req: RegisterReq): RegisterRes
    @POST("auth/login")            suspend fun login(@Body req: LoginReq): LoginRes
    @GET("auth/profile")           suspend fun getProfile(): ProfileRes
    @PUT("auth/profile")           suspend fun updateProfile(@Body req: ProfileUpdateReq): ProfileRes
    @PUT("auth/change-password")   suspend fun changePassword(@Body req: ChangePasswordReq): Map<String, Boolean>
    @POST("auth/forgot-password")  suspend fun forgotPassword(@Body req: ForgotPasswordReq): ForgotPasswordRes
    @POST("auth/reset-password")   suspend fun resetPassword(@Body req: ResetPasswordReq): Map<String, Boolean>
    @POST("auth/onboarding")       suspend fun onboarding(@Body req: OnboardingReq): ProfileRes
    @POST("auth/logout")           suspend fun logout(@Body req: Map<String, String> = emptyMap()): Map<String, Boolean>
    @DELETE("auth/account")        suspend fun deleteAccount(): Unit
    @POST("auth/fcm-token")        suspend fun registerFcmToken(@Body req: FcmTokenReq): Map<String, String>
    @DELETE("auth/fcm-token")      suspend fun deactivateFcmToken(@Body req: FcmTokenReq): Map<String, Boolean>

    // Checkin
    @POST("checkin/start")             suspend fun checkinStart(@Body req: StartCheckinReq): StartCheckinRes
    @GET("checkin/next")               suspend fun checkinNext(@Query("session_id") sessionId: String): NextQuestionRes
    @POST("checkin/answer")            suspend fun checkinAnswer(@Body req: AnswerReq): AnswerRes
    @POST("checkin/finish")            suspend fun checkinFinish(@Body req: FinishReq): FinishRes
    @GET("checkin/yesterday-todos")    suspend fun yesterdayTodos(): YesterdayTodosRes
    @POST("checkin/yesterday-rating")  suspend fun saveYesterdayRating(@Body req: YesterdayRatingReq): Map<String, Boolean>

    // Diary
    @GET("diary/entry/today")                   suspend fun diaryToday(): DiaryEntryRes
    @GET("diary/entries/{entryId}")             suspend fun diaryById(@Path("entryId") id: String): DiaryEntryRes
    @PUT("diary/entries/{entryId}")             suspend fun editDiary(@Path("entryId") id: String, @Body req: DiaryEditReq): DiaryEntryRes
    @POST("diary/entries/{entryId}/archive")    suspend fun archiveDiary(@Path("entryId") id: String): Map<String, Boolean>
    @DELETE("diary/entries/{entryId}/archive")  suspend fun unarchiveDiary(@Path("entryId") id: String): Map<String, Boolean>
    @GET("diary/entries/{entryId}/photos")      suspend fun getPhotos(@Path("entryId") id: String): List<DiaryPhotoRes>
    @Multipart
    @POST("diary/entries/{entryId}/photos")
    suspend fun uploadPhoto(
        @Path("entryId") id: String,
        @Part file: MultipartBody.Part,
        @Query("sortOrder") sortOrder: Int = 0,
        @Query("rotation")  rotation: Int = 0,
    ): DiaryPhotoRes
    @DELETE("diary/entries/{entryId}/photos/{photoId}")
    suspend fun deletePhoto(@Path("entryId") entryId: String, @Path("photoId") photoId: String): Unit

    // Feedback
    @GET("feedback/today")     suspend fun feedbackToday(): FeedbackRes
    @POST("feedback/rate")     suspend fun feedbackRate(@Body req: RateReq): Map<String, Boolean>
    @POST("feedback/complete") suspend fun feedbackComplete(@Body req: CompleteReq): Map<String, Boolean>

    // Insight graph (6축 웰니스)
    @GET("insight/graph")      suspend fun insightGraph(@Query("range") range: String = "week"): InsightGraphRes

    // Events
    @POST("events/bulk")       suspend fun eventsBulk(@Body req: BulkEventsReq): BulkEventsRes

    // Calendar
    @GET("calendar")           suspend fun calendarMonth(@Query("month") month: String): List<CalendarItem>
    @GET("calendar/day")       suspend fun calendarDay(@Query("date") date: String): CalendarDayRes

    // Calendar events
    @GET("calendar/events")    suspend fun calendarEvents(@Query("date") date: String? = null, @Query("from") from: String? = null, @Query("to") to: String? = null): List<CalendarEventRes>
    @POST("calendar/events")   suspend fun createCalendarEvent(@Body req: CalendarEventReq): CalendarEventRes
    @PUT("calendar/events/{eventId}") suspend fun updateCalendarEvent(@Path("eventId") id: String, @Body req: CalendarEventReq): CalendarEventRes
    @DELETE("calendar/events/{eventId}") suspend fun deleteCalendarEvent(@Path("eventId") id: String): Unit
}
