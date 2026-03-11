package com.dailylog.data.remote.api

import com.dailylog.data.remote.dto.*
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

    // Checkin
    @POST("checkin/start")  suspend fun checkinStart(@Body req: StartCheckinReq): StartCheckinRes
    @GET("checkin/next")    suspend fun checkinNext(@Query("session_id") sessionId: String): NextQuestionRes
    @POST("checkin/answer") suspend fun checkinAnswer(@Body req: AnswerReq): AnswerRes
    @POST("checkin/finish") suspend fun checkinFinish(@Body req: FinishReq): FinishRes

    // Diary
    @GET("diary/entry/today")        suspend fun diaryToday(): DiaryEntryRes
    @GET("diary/entries/{entryId}")  suspend fun diaryById(@Path("entryId") id: String): DiaryEntryRes

    // Feedback
    @GET("feedback/today")     suspend fun feedbackToday(): FeedbackRes
    @POST("feedback/rate")     suspend fun feedbackRate(@Body req: RateReq): Map<String, Boolean>
    @POST("feedback/complete") suspend fun feedbackComplete(@Body req: CompleteReq): Map<String, Boolean>

    // Events
    @POST("events/bulk") suspend fun eventsBulk(@Body req: BulkEventsReq): BulkEventsRes

    // Calendar
    @GET("calendar")     suspend fun calendarMonth(@Query("month") month: String): List<CalendarItem>
    @GET("calendar/day") suspend fun calendarDay(@Query("date") date: String): List<DiaryEntryRes>
}
