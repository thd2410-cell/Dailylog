package com.dailylog.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailylog.data.device.CalendarProviderStore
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
import java.time.temporal.TemporalAdjusters
import kotlin.math.ceil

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
                sessionStore.saveProfile(res.nickname)
                sessionStore.setOnboardingDone(res.onboardingDone)
                RetrofitProvider.invalidate()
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
                sessionStore.saveProfile(res.nickname)
                sessionStore.setOnboardingDone(false)
                RetrofitProvider.invalidate()
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "회원가입에 실패했습니다."))
            }
        }
    }

    /** 비밀번호 찾기는 현재 지원되지 않습니다. */
    fun forgotPassword(email: String, onResult: (String, String?) -> Unit) {
        onResult("비밀번호 찾기 기능은 현재 지원되지 않습니다.", null)
    }

    /** 비밀번호 재설정은 현재 지원되지 않습니다. */
    fun resetPassword(token: String, newPassword: String, onDone: (Boolean) -> Unit) {
        onDone(false)
    }

    fun resetState() { _state.value = AuthUiState.Idle }

    private fun parseError(e: Exception, fallback: String): String {
        val msg = e.message ?: fallback
        return when {
            "409" in msg || "username_already_exists" in msg  -> "이미 사용 중인 아이디입니다."
            "401" in msg || "invalid_credentials" in msg      -> "아이디 또는 비밀번호가 올바르지 않습니다."
            "passwords_do_not_match" in msg                   -> "비밀번호가 일치하지 않습니다."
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

    private val _calendarCache = MutableStateFlow<Map<YearMonth, List<CalendarItem>>>(emptyMap())
    private val _weekStart = MutableStateFlow(
        LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
    )
    private val _monthCursor = MutableStateFlow(YearMonth.now())
    private val _weeklyFilters = MutableStateFlow(listOf("happy"))
    private val _monthlyFilters = MutableStateFlow(listOf("happy"))

    val dashboard: StateFlow<ProfileDashboardData> = combine(
        _calendarCache,
        _weekStart,
        _monthCursor,
        _weeklyFilters,
        _monthlyFilters,
    ) { cache, weekStart, monthCursor, weeklyFilters, monthlyFilters ->
        buildProfileDashboard(cache, weekStart, monthCursor, weeklyFilters, monthlyFilters)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ProfileDashboardData())

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileUiState.Loading
            try {
                _state.value = ProfileUiState.Ready(api.getProfile())
                refreshProfileCalendar()
            } catch (e: Exception) {
                _state.value = ProfileUiState.Error(e.message ?: "프로필 로딩 실패")
            }
        }
    }

    fun updateProfile(nickname: String?, gender: String?, name: String?, job: String?, region: String? = null, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _updating.value = true
            try {
                val profile = api.updateProfile(ProfileUpdateReq(nickname = nickname, gender = gender, name = name, job = job, region = region))
                sessionStore.saveProfile(profile.nickname)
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

    fun prevWeek() {
        _weekStart.value = _weekStart.value.minusWeeks(1)
        refreshProfileCalendar()
    }

    fun nextWeek() {
        _weekStart.value = _weekStart.value.plusWeeks(1)
        refreshProfileCalendar()
    }

    fun prevMonth() {
        _monthCursor.value = _monthCursor.value.minusMonths(1)
        refreshProfileCalendar()
    }

    fun nextMonth() {
        _monthCursor.value = _monthCursor.value.plusMonths(1)
        refreshProfileCalendar()
    }

    fun toggleWeeklyFilter(key: String) {
        _weeklyFilters.value = toggleProfileFilter(_weeklyFilters.value, key)
    }

    fun toggleMonthlyFilter(key: String) {
        _monthlyFilters.value = toggleProfileFilter(_monthlyFilters.value, key)
    }

    private fun refreshProfileCalendar() {
        viewModelScope.launch {
            requiredProfileMonths().forEach { month ->
                if (_calendarCache.value.containsKey(month)) return@forEach
                val items = runCatching { api.calendarMonth(month.toString()) }.getOrDefault(emptyList())
                _calendarCache.value = _calendarCache.value + (month to items)
            }
        }
    }

    private fun requiredProfileMonths(): Set<YearMonth> {
        val weekEnd = _weekStart.value.plusDays(6)
        return setOf(
            YearMonth.now(),
            YearMonth.now().minusMonths(1),
            YearMonth.from(_weekStart.value),
            YearMonth.from(weekEnd),
            _monthCursor.value,
        )
    }
}

private fun toggleProfileFilter(current: List<String>, key: String): List<String> {
    if (key in current) return current - key
    if (current.size >= 3) return current
    return current + key
}

private fun buildProfileDashboard(
    cache: Map<YearMonth, List<CalendarItem>>,
    weekStart: LocalDate,
    monthCursor: YearMonth,
    weeklyFilters: List<String>,
    monthlyFilters: List<String>,
): ProfileDashboardData {
    val allEntries = cache.values.flatten()
    val today = LocalDate.now()
    val recentEntries = allEntries.filter { entry ->
        val date = parseProfileDate(entry.date) ?: return@filter false
        !date.isBefore(today.minusDays(6)) && !date.isAfter(today)
    }
    val representativeEmotion = recentEntries
        .map { normalizeProfileEmotion(it.dominantEmotion) }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
        ?: "happy"

    val datesWithEntry = allEntries.mapNotNull { parseProfileDate(it.date) }.toSet()
    var streak = 0
    var cursor = today
    while (cursor in datesWithEntry) {
        streak += 1
        cursor = cursor.minusDays(1)
    }

    val safeWeeklyFilters = weeklyFilters.ifEmpty { listOf("happy") }
    val safeMonthlyFilters = monthlyFilters.ifEmpty { listOf("happy") }

    val weeklyPoints = (0..6).map { offset ->
        val date = weekStart.plusDays(offset.toLong())
        val entry = cache[YearMonth.from(date)]?.firstOrNull { it.date == date.toString() }
        ProfileGraphPoint(date, safeWeeklyFilters.associateWith { valueForProfileFilter(entry, it) })
    }

    val monthlyPoints = (1..monthCursor.lengthOfMonth()).map { day ->
        val date = monthCursor.atDay(day)
        val entry = cache[monthCursor]?.firstOrNull { it.date == date.toString() }
        ProfileGraphPoint(date, safeMonthlyFilters.associateWith { valueForProfileFilter(entry, it) })
    }

    return ProfileDashboardData(
        representativeEmotion = representativeEmotion,
        streakDays = streak,
        weeklyTitle = "${weekStart.monthValue}월 ${profileWeekOfMonth(weekStart)}주차",
        monthlyTitle = "${monthCursor.year}년 ${monthCursor.monthValue}월",
        weeklyPoints = weeklyPoints,
        monthlyPoints = monthlyPoints,
        weeklyFilters = safeWeeklyFilters,
        monthlyFilters = safeMonthlyFilters,
    )
}

private fun parseProfileDate(raw: String): LocalDate? = runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()

private fun normalizeProfileEmotion(raw: String): String = when (raw.lowercase()) {
    "sad", "sadness" -> "sad"
    "fear", "fearful" -> "fearful"
    "angry", "anger" -> "angry"
    "happy", "happiness" -> "happy"
    "surprised", "surprise" -> "surprised"
    "disgust" -> "disgust"
    else -> "happy"
}

private fun valueForProfileFilter(entry: CalendarItem?, key: String): Float {
    if (entry == null) return 0f
    return when (key) {
        "stability", "achievement", "energy", "connection", "joy", "ease" ->
            (entry.wellnessMetrics[key] ?: 0.0).coerceIn(0.0, 1.0).toFloat()
        else -> {
            val aliases = when (key) {
                "sad" -> listOf("sad", "sadness")
                "fearful" -> listOf("fearful", "fear")
                "angry" -> listOf("angry", "anger")
                "happy" -> listOf("happy", "happiness")
                "surprised" -> listOf("surprised", "surprise")
                "disgust" -> listOf("disgust")
                else -> listOf(key)
            }
            val moodValue = aliases.maxOfOrNull { alias -> entry.moodVector[alias] ?: 0.0 } ?: 0.0
            if (moodValue > 0.0) moodValue.coerceIn(0.0, 1.0).toFloat()
            else if (normalizeProfileEmotion(entry.dominantEmotion) == key) 1f else 0f
        }
    }
}

private fun profileWeekOfMonth(date: LocalDate): Int {
    val first = date.withDayOfMonth(1)
    val offset = first.dayOfWeek.value - 1
    return ceil((date.dayOfMonth + offset) / 7.0).toInt().coerceAtLeast(1)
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
                            title           = entry.title,
                            content         = entry.content,
                            tags            = entry.tags,
                            moodVector      = entry.moodVector,
                            dominantEmotion = entry.dominantEmotion,
                            ekmanEmotions   = entry.ekmanEmotions,
                            wellnessMetrics = entry.wellnessMetrics,
                            tomorrowAction  = entry.tomorrowAction,
                            highlights      = entry.highlights,
                            challenges      = entry.challenges,
                            modelVersion    = "diary-v2",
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
                _state.value = if (res.todos.isEmpty()) PrevDayState.NoAction
                               else PrevDayState.HasAction(res)
            } catch (e: Exception) {
                _state.value = PrevDayState.NoAction
            }
        }
    }

    fun dismiss() {
        _state.value = PrevDayState.Done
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
    object Loading                               : InsightUiState()
    data class Ready(val graph: InsightGraphRes) : InsightUiState()
    data class Error(val msg: String)            : InsightUiState()
}

class InsightViewModel(private val api: ApiService) : ViewModel() {

    private val _state = MutableStateFlow<InsightUiState>(InsightUiState.Loading)
    val state: StateFlow<InsightUiState> = _state.asStateFlow()

    private val _range = MutableStateFlow("week")
    val range: StateFlow<String> = _range.asStateFlow()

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
    object Idle                               : CalendarDayState()
    object Loading                            : CalendarDayState()
    data class Ready(val day: CalendarDayRes) : CalendarDayState()
    data class Error(val msg: String)         : CalendarDayState()
}

class CalendarViewModel(
    private val api: ApiService,
    context: Context,
) : ViewModel() {

    private val calendarProviderStore = CalendarProviderStore(context.applicationContext)

    private val _month    = MutableStateFlow(YearMonth.now())
    private val _entries  = MutableStateFlow<List<CalendarItem>>(emptyList())
    private val _dayState = MutableStateFlow<CalendarDayState>(CalendarDayState.Idle)
    private val _events   = MutableStateFlow<List<CalendarEventRes>>(emptyList())
    private val _holidayDates = MutableStateFlow<Set<String>>(emptySet())
    private val _holidayNames = MutableStateFlow<Map<String, String>>(emptyMap())
    private var selectedDate: String? = null

    val month    : StateFlow<YearMonth>           = _month.asStateFlow()
    val entries  : StateFlow<List<CalendarItem>>  = _entries.asStateFlow()
    val dayState : StateFlow<CalendarDayState>    = _dayState.asStateFlow()
    val events   : StateFlow<List<CalendarEventRes>> = _events.asStateFlow()
    val holidayDates: StateFlow<Set<String>> = _holidayDates.asStateFlow()
    val holidayNames: StateFlow<Map<String, String>> = _holidayNames.asStateFlow()

    val selected : StateFlow<DiaryEntryRes?> = _dayState.map {
        (it as? CalendarDayState.Ready)?.day?.diaries?.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init { loadMonth() }

    fun prevMonth() { _month.value = _month.value.minusMonths(1); loadMonth() }
    fun nextMonth() { _month.value = _month.value.plusMonths(1);  loadMonth() }

    fun openDate(date: String) {
        val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return
        _month.value = YearMonth.from(parsed)
        selectedDate = date
        loadMonth()
        selectDay(date)
    }

    private fun loadMonth() {
        viewModelScope.launch {
            try { _entries.value = api.calendarMonth(_month.value.toString()) } catch (_: Exception) {}
            val baseHolidayInfo = buildBaseHolidayInfo(_month.value)
            val providerHolidayInfo = calendarProviderStore.getHolidayInfoForMonth(_month.value)
            _holidayNames.value = baseHolidayInfo + providerHolidayInfo
            _holidayDates.value = _holidayNames.value.keys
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

    fun createEvent(req: CalendarEventReq, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            var success = false

            runCatching {
                val ev = api.createCalendarEvent(req)
                _events.value = _events.value + ev
                success = true
            }

            if (calendarProviderStore.insertEvent(req) != null) {
                success = true
            }

            selectedDate = req.dateLocal
            refreshSelectedDay()
            onDone(success)
        }
    }

    fun updateEvent(eventId: String, req: CalendarEventReq, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val ev = api.updateCalendarEvent(eventId, req)
                _events.value = _events.value.map { if (it.eventId == eventId) ev else it }
                refreshSelectedDay()
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun deleteEvent(eventId: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val deleted = if (eventId.startsWith("device:")) {
                calendarProviderStore.deleteEvent(eventId)
            } else {
                runCatching { api.deleteCalendarEvent(eventId) }.isSuccess
            }

            if (deleted) {
                _events.value = _events.value.filter { it.eventId != eventId }
                refreshSelectedDay()
            }
            onDone(deleted)
        }
    }

    private fun refreshSelectedDay() {
        selectedDate?.let { selectDay(it) }
    }

    private fun mergeEvents(
        remoteEvents: List<CalendarEventRes>,
        deviceEvents: List<CalendarEventRes>,
    ): List<CalendarEventRes> {
        return (remoteEvents + deviceEvents)
            .distinctBy { it.eventId }
            .sortedWith(compareBy<CalendarEventRes> { it.startTime.ifBlank { "99:99" } }.thenBy { it.title })
    }

    private fun buildBaseHolidayInfo(month: YearMonth): Map<String, String> {
        val fixedMonthDays = mapOf(
            "01-01" to "신정",
            "03-01" to "삼일절",
            "05-05" to "어린이날",
            "06-06" to "현충일",
            "08-15" to "광복절",
            "10-03" to "개천절",
            "10-09" to "한글날",
            "12-25" to "성탄절",
        )
        val movable = mapOf(
            2025 to mapOf(
                "2025-01-27" to "설날 연휴",
                "2025-01-28" to "설날 연휴",
                "2025-01-29" to "설날",
                "2025-01-30" to "설날 대체공휴일",
                "2025-05-06" to "어린이날 대체공휴일",
                "2025-06-03" to "대통령 선거일",
                "2025-10-05" to "추석 연휴",
                "2025-10-06" to "추석",
                "2025-10-07" to "추석 연휴",
                "2025-10-08" to "추석 대체공휴일",
            ),
            2026 to mapOf(
                "2026-02-16" to "설날 연휴",
                "2026-02-17" to "설날",
                "2026-02-18" to "설날 연휴",
                "2026-03-02" to "삼일절 대체공휴일",
                "2026-05-24" to "부처님오신날",
                "2026-05-25" to "부처님오신날 대체공휴일",
                "2026-06-03" to "전국동시지방선거",
                "2026-08-17" to "광복절 대체공휴일",
                "2026-09-24" to "추석 연휴",
                "2026-09-25" to "추석",
                "2026-09-26" to "추석 연휴",
                "2026-10-05" to "개천절 대체공휴일",
            ),
            2027 to mapOf(
                "2027-02-06" to "설날",
                "2027-02-08" to "설날 대체공휴일",
                "2027-05-13" to "부처님오신날",
                "2027-09-14" to "추석 연휴",
                "2027-09-15" to "추석",
                "2027-09-16" to "추석 연휴",
                "2027-10-11" to "한글날 대체공휴일",
            ),
        )

        val fixed = (1..month.lengthOfMonth())
            .map { month.atDay(it) }
            .mapNotNull { date ->
                val key = "%02d-%02d".format(date.monthValue, date.dayOfMonth)
                fixedMonthDays[key]?.let { holidayName -> date.toString() to holidayName }
            }
            .toMap()

        val movableForMonth = movable[month.year]
            .orEmpty()
            .filterKeys { it.startsWith("${month.year}-${"%02d".format(month.monthValue)}") }

        return fixed + movableForMonth
    }
}
