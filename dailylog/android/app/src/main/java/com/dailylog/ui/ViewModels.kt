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
import java.time.LocalDate
import java.time.YearMonth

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

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = api.login(LoginReq(email, password))
                sessionStore.saveSession(res.userId, res.token)
                sessionStore.saveProfile(res.email, res.nickname, res.ageGroup)
                RetrofitProvider.invalidate()
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "로그인에 실패했습니다."))
            }
        }
    }

    fun register(email: String, password: String, nickname: String, ageGroup: String, gender: String?) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = api.register(RegisterReq(email, password, nickname, ageGroup, gender))
                sessionStore.saveSession(res.userId, res.token)
                sessionStore.saveProfile(res.email, res.nickname, ageGroup)
                RetrofitProvider.invalidate()
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "회원가입에 실패했습니다."))
            }
        }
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
            "409" in msg || "email_already_exists" in msg -> "이미 사용 중인 이메일입니다."
            "401" in msg || "invalid_credentials" in msg  -> "이메일 또는 비밀번호가 올바르지 않습니다."
            "400" in msg                                   -> "입력값을 확인해주세요."
            else                                           -> fallback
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
                val profile = api.getProfile()
                _state.value = ProfileUiState.Ready(profile)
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
}

// ── CheckinViewModel ──────────────────────────────────────────────────────────

sealed class CheckinUiState {
    object Idle                                                              : CheckinUiState()
    object LoadingQuestion                                                   : CheckinUiState()
    data class Question(val q: NextQuestionRes)                              : CheckinUiState()
    object GeneratingDiary                                                   : CheckinUiState()
    data class DiaryReady(val res: FinishRes)                                : CheckinUiState()
    data class Error(val msg: String, val canRetry: Boolean = true)         : CheckinUiState()
}

class CheckinViewModel(
    private val api: ApiService,
    private val userId: String,
    private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow<CheckinUiState>(CheckinUiState.Idle)
    val state: StateFlow<CheckinUiState> = _state.asStateFlow()

    // Fix 5: filledSlots StateFlow 추가 — MainActivity.collectAsStateWithLifecycle 연결
    private val _filledSlots = MutableStateFlow<Set<String>>(emptySet())
    val filledSlots: StateFlow<Set<String>> = _filledSlots.asStateFlow()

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
                        FinishRes(entry.entryId, DiaryData(entry.title, entry.content, entry.tags,
                            entry.moodVector, entry.tomorrowAction, entry.highlights, entry.challenges, "diary-v1"))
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
            if (q.type == "finish") generateDiary()
            else { currentQuestion = q; _state.value = CheckinUiState.Question(q) }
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
                // Fix 5: slot 완료 시 filledSlots 업데이트
                q.slot?.let { _filledSlots.value = _filledSlots.value + it }
                if (res.status == "finished") generateDiary()
                else fetchNextQuestion()
            } catch (e: Exception) {
                _state.value = CheckinUiState.Error(e.message ?: "저장 실패")
            }
        }
    }

    // Fix 10: retry() 함수가 Error 상태에서 호출되도록 public으로 노출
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

    // Fix 11: 오류 후 재시도
    fun retry() { load() }
}

// ── CalendarViewModel ─────────────────────────────────────────────────────────

class CalendarViewModel(private val api: ApiService) : ViewModel() {

    private val _month    = MutableStateFlow(YearMonth.now())
    private val _entries  = MutableStateFlow<List<CalendarItem>>(emptyList())
    private val _selected = MutableStateFlow<DiaryEntryRes?>(null)

    val month    : StateFlow<YearMonth>          = _month.asStateFlow()
    val entries  : StateFlow<List<CalendarItem>> = _entries.asStateFlow()
    val selected : StateFlow<DiaryEntryRes?>     = _selected.asStateFlow()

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
            try {
                _selected.value = api.calendarDay(date).firstOrNull()
            } catch (_: Exception) {}
        }
    }
}
