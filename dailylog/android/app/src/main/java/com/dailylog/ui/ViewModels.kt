package com.dailylog.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.*
import com.dailylog.data.worker.OfflineQueue
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

// ── AuthViewModel ─────────────────────────────────────────────────────────────

sealed class AuthUiState {
    object Idle    : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val userId: String) : AuthUiState()
    data class Error(val msg: String)      : AuthUiState()
}

class AuthViewModel(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = api.login(LoginReq(username, password))
                sessionStore.saveSession(res.userId, res.token)
                sessionStore.saveProfile(res.email, res.nickname, res.ageGroup)
                sessionStore.setOnboardingDone(res.onboardingDone)
                RetrofitProvider.invalidate()
                registerDeviceToken()
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "로그인에 실패했습니다."))
            }
        }
    }

    fun register(req: RegisterReq) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = api.register(req)
                sessionStore.saveSession(res.userId, res.token)
                sessionStore.saveProfile(res.email, res.nickname, req.ageGroup)
                sessionStore.setOnboardingDone(false)
                RetrofitProvider.invalidate()
                registerDeviceToken()
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "회원가입에 실패했습니다."))
            }
        }
    }

    private suspend fun registerDeviceToken() {
        try {
            val deviceId = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ) ?: UUID.randomUUID().toString()
            val token = sessionStore.fcmToken() ?: deviceId
            sessionStore.saveFcmToken(token)
            RetrofitProvider.get(context).registerFcmToken(FcmTokenReq(token = token, deviceId = deviceId))
        } catch (_: Exception) {}
    }

    fun forgotPassword(email: String, onResult: (String, String?) -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = api.forgotPassword(ForgotPasswordReq(email))
                _state.value = AuthUiState.Idle
                onResult(res.message, res.resetToken)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "요청에 실패했습니다."))
                onResult("오류가 발생했습니다.", null)
            }
        }
    }

    fun resetPassword(token: String, newPassword: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                api.resetPassword(ResetPasswordReq(token, newPassword))
                _state.value = AuthUiState.Idle
                onDone(true)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "비밀번호 재설정에 실패했습니다."))
                onDone(false)
            }
        }
    }

    fun resetState() { _state.value = AuthUiState.Idle }

    private fun parseError(e: Exception, fallback: String): String {
        val msg = e.message ?: fallback
        return when {
            "409" in msg || "email_already_exists" in msg     -> "이미 사용 중인 이메일입니다."
            "409" in msg || "username_already_exists" in msg  -> "이미 사용 중인 아이디입니다."
            "401" in msg || "invalid_credentials" in msg      -> "아이디 또는 비밀번호가 올바르지 않습니다."
            "passwords_do_not_match" in msg                   -> "비밀번호가 일치하지 않습니다."
            "privacy_consent_required" in msg                 -> "개인정보 수집에 동의해주세요."
            "400" in msg                                       -> "입력값을 확인해주세요."
            else                                               -> fallback
        }
    }
}

// ── OnboardingViewModel (us-f-003) ────────────────────────────────────────────

sealed class OnboardingUiState {
    object Idle    : OnboardingUiState()
    object Loading : OnboardingUiState()
    object Done    : OnboardingUiState()
    data class Error(val msg: String) : OnboardingUiState()
}

class OnboardingViewModel(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _state = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Idle)
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun submit(purposes: List<String>, interests: List<String>) {
        viewModelScope.launch {
            _state.value = OnboardingUiState.Loading
            try {
                api.onboarding(OnboardingReq(purposes, interests))
                sessionStore.setOnboardingDone(true)
                _state.value = OnboardingUiState.Done
            } catch (e: Exception) {
                _state.value = OnboardingUiState.Error(e.message ?: "온보딩 저장 실패")
            }
        }
    }
}

// ── ProfileViewModel ──────────────────────────────────────────────────────────

sealed class ProfileUiState {
    object Loading                              : ProfileUiState()
    data class Ready(val profile: ProfileRes)   : ProfileUiState()
    data class Error(val msg: String)           : ProfileUiState()
}

class ProfileViewModel(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _state    = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _updating = MutableStateFlow(false)
    val updating: StateFlow<Boolean> = _updating.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileUiState.Loading
            try {
                _state.value = ProfileUiState.Ready(api.getProfile())
            } catch (e: Exception) {
                _state.value = ProfileUiState.Error(e.message ?: "프로필 로딩 실패")
            }
        }
    }

    fun updateProfile(nickname: String?, ageGroup: String?, gender: String?, locale: String?, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _updating.value = true
            try {
                val profile = api.updateProfile(ProfileUpdateReq(nickname, ageGroup, gender, locale))
                sessionStore.saveProfile(profile.email ?: "", profile.nickname ?: "", profile.ageGroup)
                _state.value = ProfileUiState.Ready(profile)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            } finally {
                _updating.value = false
            }
        }
    }

    fun changePassword(current: String, new: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _updating.value = true
            try {
                api.changePassword(ChangePasswordReq(current, new))
                onDone(true, "비밀번호가 변경되었습니다.")
            } catch (e: Exception) {
                val msg = if ("401" in (e.message ?: "") || "wrong_current_password" in (e.message ?: ""))
                    "현재 비밀번호가 올바르지 않습니다." else "비밀번호 변경에 실패했습니다."
                onDone(false, msg)
            } finally {
                _updating.value = false
            }
        }
    }

    fun deleteAccount(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _updating.value = true
            try {
                api.deleteAccount()
                sessionStore.clear()
                RetrofitProvider.invalidate()
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            } finally {
                _updating.value = false
            }
        }
    }
}

// ── CheckinViewModel ──────────────────────────────────────────────────────────

sealed class CheckinUiState {
    object Idle                                                         : CheckinUiState()
    object LoadingQuestion                                              : CheckinUiState()
    data class Question(val q: NextQuestionRes, val filledCount: Int)  : CheckinUiState()
    object GeneratingDiary                                              : CheckinUiState()
    data class DiaryReady(val res: FinishRes)                          : CheckinUiState()
    data class Error(val msg: String, val canRetry: Boolean = true)    : CheckinUiState()
}

class CheckinViewModel(
    private val api: ApiService,
    private val userId: String,
    private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow<CheckinUiState>(CheckinUiState.Idle)
    val state: StateFlow<CheckinUiState> = _state.asStateFlow()

    private val _filledSlots = MutableStateFlow<Set<String>>(emptySet())
    val filledSlots: StateFlow<Set<String>> = _filledSlots.asStateFlow()

    // 5개 이상 채우면 일기 생성 가능
    val canGenerateDiary: StateFlow<Boolean> = _filledSlots.map { it.size >= 5 }.stateIn(
        viewModelScope, SharingStarted.Lazily, false
    )

    private var sessionId: String? = null
    private var currentQuestion: NextQuestionRes? = null

    fun start() {
        viewModelScope.launch {
            _state.value = CheckinUiState.LoadingQuestion
            try {
                val sess = api.checkinStart(StartCheckinReq(dateLocal = LocalDate.now().toString()))
                sessionId = sess.sessionId
                if (sess.status == "generated") {
                    val entry = api.diaryToday()
                    _state.value = CheckinUiState.DiaryReady(
                        FinishRes(entry.entryId, DiaryData(
                            title          = entry.title,
                            content        = entry.content,
                            tags           = entry.tags,
                            moodVector     = entry.moodVector,
                            dominantEmotion = entry.dominantEmotion,
                            ekmanEmotions  = entry.ekmanEmotions,
                            wellnessMetrics = entry.wellnessMetrics,
                            tomorrowAction = entry.tomorrowAction,
                            highlights     = entry.highlights,
                            challenges     = entry.challenges,
                            modelVersion   = "diary-v2",
                        ))
                    )
                    return@launch
                }
                fetchNextQuestion()
            } catch (e: Exception) {
                _state.value = CheckinUiState.Error(e.message ?: "네트워크 오류")
            }
        }
    }

    private suspend fun fetchNextQuestion() {
        val sid = sessionId ?: return
        _state.value = CheckinUiState.LoadingQuestion
        try {
            val q = api.checkinNext(sid)
            if (q.type == "finish") {
                // 서버가 종료를 알릴 때만 자동 생성
                generateDiary()
            } else {
                currentQuestion = q
                _state.value = CheckinUiState.Question(q, _filledSlots.value.size)
            }
        } catch (e: Exception) {
            _state.value = CheckinUiState.Error(e.message ?: "질문 로딩 실패")
        }
    }

    fun submitAnswer(answerPayload: Map<String, Any>) {
        val sid = sessionId ?: return
        val q   = currentQuestion ?: return
        viewModelScope.launch {
            OfflineQueue.enqueue(context, userId, "interaction",
                payload = mapOf("slot" to (q.slot ?: ""), "session_id" to sid))
            try {
                val res = api.checkinAnswer(AnswerReq(sid, q.slot ?: "", q.question ?: "", answerPayload))
                q.slot?.let { _filledSlots.value = _filledSlots.value + it }
                if (res.status == "finished") generateDiary()
                else fetchNextQuestion()
            } catch (e: Exception) {
                _state.value = CheckinUiState.Error(e.message ?: "저장 실패")
            }
        }
    }

    // 사용자가 5개 이상 채우고 일기 생성 버튼 누를 때
    fun generateDiaryNow() {
        viewModelScope.launch { generateDiary() }
    }

    fun retry() {
        viewModelScope.launch { fetchNextQuestion() }
    }

    private suspend fun generateDiary() {
        val sid = sessionId ?: return
        _state.value = CheckinUiState.GeneratingDiary
        try {
            val res = api.checkinFinish(FinishReq(sid))
            _state.value = CheckinUiState.DiaryReady(res)
        } catch (e: Exception) {
            _state.value = CheckinUiState.Error("일기 생성 실패: ${e.message}", canRetry = true)
        }
    }
}

// ── PrevDayCheckViewModel (ci-f-001) ─────────────────────────────────────────

sealed class PrevDayState {
    object Loading                                   : PrevDayState()
    object NoAction                                  : PrevDayState()
    data class HasAction(val res: YesterdayTodosRes) : PrevDayState()
    object Done                                      : PrevDayState()
    data class Error(val msg: String)                : PrevDayState()
}

class PrevDayCheckViewModel(private val api: ApiService) : ViewModel() {

    private val _state = MutableStateFlow<PrevDayState>(PrevDayState.Loading)
    val state: StateFlow<PrevDayState> = _state.asStateFlow()

    fun check() {
        viewModelScope.launch {
            _state.value = PrevDayState.Loading
            try {
                val res = api.yesterdayTodos()
                when {
                    res.alreadyRated -> _state.value = PrevDayState.Done
                    res.tomorrowAction["text"]?.toString().isNullOrBlank() -> _state.value = PrevDayState.NoAction
                    else -> _state.value = PrevDayState.HasAction(res)
                }
            } catch (e: Exception) {
                _state.value = PrevDayState.NoAction
            }
        }
    }

    fun submitRating(rating: Int, comment: String? = null) {
        viewModelScope.launch {
            try {
                api.saveYesterdayRating(YesterdayRatingReq(rating, comment))
                _state.value = PrevDayState.Done
            } catch (e: Exception) {
                _state.value = PrevDayState.Error(e.message ?: "별점 저장 실패")
            }
        }
    }
}

// ── DiaryViewModel (di-f-003 + di-f-002) ─────────────────────────────────────

sealed class DiaryEditState {
    object Idle                                  : DiaryEditState()
    object Loading                               : DiaryEditState()
    data class Success(val entry: DiaryEntryRes) : DiaryEditState()
    data class Error(val msg: String)            : DiaryEditState()
}

class DiaryViewModel(
    private val api: ApiService,
    private val context: Context,
) : ViewModel() {

    private val _editState = MutableStateFlow<DiaryEditState>(DiaryEditState.Idle)
    val editState: StateFlow<DiaryEditState> = _editState.asStateFlow()

    private val _photos = MutableStateFlow<List<DiaryPhotoRes>>(emptyList())
    val photos: StateFlow<List<DiaryPhotoRes>> = _photos.asStateFlow()

    fun editDiary(entryId: String, req: DiaryEditReq) {
        viewModelScope.launch {
            _editState.value = DiaryEditState.Loading
            try {
                val updated = api.editDiary(entryId, req)
                _editState.value = DiaryEditState.Success(updated)
            } catch (e: Exception) {
                _editState.value = DiaryEditState.Error(e.message ?: "수정 실패")
            }
        }
    }

    fun archiveDiary(entryId: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try { api.archiveDiary(entryId); onDone(true) }
            catch (e: Exception) { onDone(false) }
        }
    }

    fun loadPhotos(entryId: String) {
        viewModelScope.launch {
            try { _photos.value = api.getPhotos(entryId) } catch (_: Exception) {}
        }
    }

    fun uploadPhoto(entryId: String, file: File, sortOrder: Int = 0) {
        viewModelScope.launch {
            try {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", file.name, requestFile)
                val photo = api.uploadPhoto(entryId, part, sortOrder)
                _photos.value = _photos.value + photo
            } catch (_: Exception) {}
        }
    }

    fun deletePhoto(entryId: String, photoId: String) {
        viewModelScope.launch {
            try {
                api.deletePhoto(entryId, photoId)
                _photos.value = _photos.value.filter { it.photoId != photoId }
            } catch (_: Exception) {}
        }
    }

    fun resetEditState() { _editState.value = DiaryEditState.Idle }
}

// ── FeedbackViewModel ─────────────────────────────────────────────────────────

sealed class FeedbackUiState {
    object Loading                         : FeedbackUiState()
    data class Ready(val res: FeedbackRes) : FeedbackUiState()
    data class Error(val msg: String)      : FeedbackUiState()
}

class FeedbackViewModel(
    private val api: ApiService,
    private val userId: String,
    private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow<FeedbackUiState>(FeedbackUiState.Loading)
    val state: StateFlow<FeedbackUiState> = _state.asStateFlow()

    private var currentRecId: String? = null

    fun load() {
        viewModelScope.launch {
            _state.value = FeedbackUiState.Loading
            try {
                val res = api.feedbackToday()
                currentRecId = res.recId
                _state.value = FeedbackUiState.Ready(res)
            } catch (e: Exception) {
                _state.value = FeedbackUiState.Error(e.message ?: "피드백 로딩 실패")
            }
        }
    }

    fun onItemChosen(itemId: String) {
        val recId = currentRecId ?: return
        viewModelScope.launch {
            OfflineQueue.enqueue(context, userId, "interaction", itemId,
                payload = mapOf("rec_id" to recId, "action" to "chosen"))
        }
    }

    fun submitRating(itemId: String, rating: Int) {
        val recId = currentRecId ?: return
        viewModelScope.launch {
            try {
                api.feedbackRate(RateReq(recId, itemId, rating))
            } catch (e: Exception) {
                OfflineQueue.enqueue(context, userId, "rating", itemId,
                    payload = mapOf("rating" to rating, "rec_id" to recId))
            }
        }
    }

    fun onItemCompleted(itemId: String, moodAfter: Map<String, Double>?) {
        viewModelScope.launch {
            try {
                api.feedbackComplete(CompleteReq(itemId, moodAfter))
            } catch (e: Exception) {
                OfflineQueue.enqueue(context, userId, "completion", itemId,
                    payload = mapOf("mood_after" to (moodAfter ?: emptyMap<String, Double>())))
            }
        }
    }

    fun retry() { load() }
}

// ── InsightViewModel (6축 웰니스 그래프) ──────────────────────────────────────

sealed class InsightUiState {
    object Loading                              : InsightUiState()
    data class Ready(val graph: InsightGraphRes) : InsightUiState()
    data class Error(val msg: String)           : InsightUiState()
}

class InsightViewModel(private val api: ApiService) : ViewModel() {

    private val _state = MutableStateFlow<InsightUiState>(InsightUiState.Loading)
    val state: StateFlow<InsightUiState> = _state.asStateFlow()

    private val _range = MutableStateFlow("week")
    val range: StateFlow<String> = _range.asStateFlow()

    // 표시할 축 필터 (null = 전체)
    private val _selectedAxis = MutableStateFlow<String?>(null)
    val selectedAxis: StateFlow<String?> = _selectedAxis.asStateFlow()

    init { load("week") }

    fun load(range: String) {
        _range.value = range
        viewModelScope.launch {
            _state.value = InsightUiState.Loading
            try {
                _state.value = InsightUiState.Ready(api.insightGraph(range))
            } catch (e: Exception) {
                _state.value = InsightUiState.Error(e.message ?: "그래프 로딩 실패")
            }
        }
    }

    fun setAxis(axis: String?) { _selectedAxis.value = axis }
}

// ── CalendarViewModel ─────────────────────────────────────────────────────────

sealed class CalendarDayState {
    object Idle                                    : CalendarDayState()
    object Loading                                 : CalendarDayState()
    data class Ready(val day: CalendarDayRes)      : CalendarDayState()
    data class Error(val msg: String)              : CalendarDayState()
}

class CalendarViewModel(private val api: ApiService) : ViewModel() {

    private val _month    = MutableStateFlow(YearMonth.now())
    private val _entries  = MutableStateFlow<List<CalendarItem>>(emptyList())
    private val _dayState = MutableStateFlow<CalendarDayState>(CalendarDayState.Idle)
    private val _events   = MutableStateFlow<List<CalendarEventRes>>(emptyList())

    val month    : StateFlow<YearMonth>        = _month.asStateFlow()
    val entries  : StateFlow<List<CalendarItem>> = _entries.asStateFlow()
    val dayState : StateFlow<CalendarDayState>  = _dayState.asStateFlow()
    val events   : StateFlow<List<CalendarEventRes>> = _events.asStateFlow()

    // 하위 호환
    val selected : StateFlow<DiaryEntryRes?> = _dayState.map {
        (it as? CalendarDayState.Ready)?.day?.diaries?.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init { loadMonth() }

    fun prevMonth() { _month.value = _month.value.minusMonths(1); loadMonth() }
    fun nextMonth() { _month.value = _month.value.plusMonths(1);  loadMonth() }

    private fun loadMonth() {
        viewModelScope.launch {
            try { _entries.value = api.calendarMonth(_month.value.toString()) } catch (_: Exception) {}
        }
    }

    fun selectDay(date: String) {
        viewModelScope.launch {
            _dayState.value = CalendarDayState.Loading
            try {
                val dayRes = api.calendarDay(date)
                _dayState.value = CalendarDayState.Ready(dayRes)
                _events.value   = dayRes.events
            } catch (e: Exception) {
                _dayState.value = CalendarDayState.Error(e.message ?: "날짜 로딩 실패")
            }
        }
    }

    fun clearDay() { _dayState.value = CalendarDayState.Idle }

    // CalendarEvent CRUD
    fun createEvent(req: CalendarEventReq, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val ev = api.createCalendarEvent(req)
                _events.value = _events.value + ev
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun updateEvent(eventId: String, req: CalendarEventReq, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val ev = api.updateCalendarEvent(eventId, req)
                _events.value = _events.value.map { if (it.eventId == eventId) ev else it }
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun deleteEvent(eventId: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                api.deleteCalendarEvent(eventId)
                _events.value = _events.value.filter { it.eventId != eventId }
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }
}
