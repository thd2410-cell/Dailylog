package com.dailylog.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailylog.data.repository.AuthRepository
import com.dailylog.data.repository.CalendarRepository
import com.dailylog.data.repository.CheckinRepository
import com.dailylog.data.repository.DiaryRepository
import com.dailylog.data.repository.FeedbackRepository
import com.dailylog.data.repository.InsightRepository
import com.dailylog.data.repository.ProfileGraphRepository
import com.dailylog.data.repository.ProfileRepository
import com.dailylog.data.remote.dto.*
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
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                val res = authRepository.login(username, password)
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
                val res = authRepository.register(req)
                _state.value = AuthUiState.Success(res.userId)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error(parseError(e, "회원가입에 실패했습니다."))
            }
        }
    }

    fun logout(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            try {
                authRepository.logout()
                _state.value = AuthUiState.Idle
                onDone(true)
            } catch (e: Exception) {
                _state.value = AuthUiState.Error("로그아웃에 실패했습니다.")
                onDone(false)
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
            "AUTH_DUPLICATE_USERNAME" in msg || "Username already exists" in msg -> "사용이 불가능한 아이디입니다."
            "409" in msg || "USER_ALREADY_EXISTS" in msg || "User already exists" in msg -> "이미 사용 중인 이메일입니다."
            "401" in msg || "invalid_credentials" in msg      -> "아이디 또는 비밀번호가 올바르지 않습니다."
            "400" in msg                                       -> msg
            else                                               -> msg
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
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Idle)
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun submit(purposes: List<String>, interests: List<String>) {
        viewModelScope.launch {
            _state.value = OnboardingUiState.Loading
            try {
                authRepository.submitOnboarding(purposes, interests)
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
    private val profileRepository: ProfileRepository,
    private val profileGraphRepository: ProfileGraphRepository,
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
    private val _weeklyFilters = MutableStateFlow<List<String>>(emptyList())
    private val _monthlyFilters = MutableStateFlow<List<String>>(emptyList())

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
                _state.value = ProfileUiState.Ready(profileRepository.getProfile())
                refreshProfileCalendar()
            } catch (e: Exception) {
                _state.value = ProfileUiState.Error(e.message ?: "프로필 로딩 실패")
            }
        }
    }

    fun updateProfile(nickname: String?, gender: String?, job: String?, region: String? = null, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            _updating.value = true
            try {
                val profile = profileRepository.updateProfile(nickname, gender, job, region)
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
                profileRepository.changePassword(current, new)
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
                profileRepository.deleteAccount()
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
            _calendarCache.value = profileGraphRepository.loadMissingMonths(
                currentCache = _calendarCache.value,
                months = requiredProfileMonths(),
            )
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
    val hasAnyDiaryData = allEntries.any { it.hasDiary }
    val representativeEmotion = recentEntries
        .filter { it.hasDiary }
        .map { normalizeProfileEmotion(it.dominantEmotion) }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
        ?: ""

    val datesWithEntry = allEntries
        .filter { it.hasDiary }
        .mapNotNull { parseProfileDate(it.date) }
        .toSet()
    var streak = 0
    var cursor = today
    while (cursor in datesWithEntry) {
        streak += 1
        cursor = cursor.minusDays(1)
    }

    val safeWeeklyFilters = weeklyFilters
    val safeMonthlyFilters = monthlyFilters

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
        hasAnyDiaryData = hasAnyDiaryData,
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
    else -> ""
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
    private val checkinRepository: CheckinRepository,
    private val userId: String,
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
                val sess = checkinRepository.start(LocalDate.now().toString())
                sessionId = sess.sessionId
                if (sess.status == "generated") {
                    _state.value = CheckinUiState.DiaryReady(checkinRepository.loadGeneratedDiary())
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
            val q = checkinRepository.nextQuestion(sid)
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
            try {
                val res = checkinRepository.submitAnswer(userId, sid, q, answerPayload)
                q.slot?.let { _filledSlots.value = _filledSlots.value + it }
                if (res.status == "completed") generateDiary()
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
            val res = checkinRepository.finish(sid)
            _state.value = CheckinUiState.DiaryReady(res)
        } catch (e: Exception) {
            _state.value = CheckinUiState.Error("일기 생성 실패: ${e.message}", canRetry = true)
        }
    }
}

// ── DiaryWriteViewModel ───────────────────────────────────────────────────────

sealed class DiaryWriteUiState {
    object Loading                        : DiaryWriteUiState()
    data class Question(val text: String) : DiaryWriteUiState()
    data class Error(val msg: String)     : DiaryWriteUiState()
    object AlreadyDone                    : DiaryWriteUiState()
    data class Done(val result: com.dailylog.data.remote.dto.FinishRes) : DiaryWriteUiState()
}

private const val MIN_SLOTS_TO_FINISH = 5

class DiaryWriteViewModel(
    private val checkinRepository: CheckinRepository,
    private val userId: String,
) : ViewModel() {

    private val _state = MutableStateFlow<DiaryWriteUiState>(DiaryWriteUiState.Loading)
    val state: StateFlow<DiaryWriteUiState> = _state.asStateFlow()

    private val _filledCount = MutableStateFlow(0)
    val filledCount: StateFlow<Int> = _filledCount.asStateFlow()

    private val _canFinish = MutableStateFlow(false)
    val canFinish: StateFlow<Boolean> = _canFinish.asStateFlow()

    private val _isFinishing = MutableStateFlow(false)
    val isFinishing: StateFlow<Boolean> = _isFinishing.asStateFlow()

    private var sessionId: String? = null
    private var currentQuestion: NextQuestionRes? = null
    private var forceResetOnNextStart = false

    fun prepareFromHome(
        onReady: () -> Unit,
        onResetRequired: () -> Unit,
        onAlreadyDone: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                val sess = checkinRepository.start(LocalDate.now().toString())
                when (sess.status) {
                    "generated" -> {
                        _state.value = DiaryWriteUiState.AlreadyDone
                        onAlreadyDone()
                    }
                    else -> {
                        val nextQuestion = runCatching {
                            checkinRepository.nextQuestion(sess.sessionId)
                        }.getOrNull()
                        if (nextQuestion?.type == "finish") {
                            forceResetOnNextStart = true
                            onResetRequired()
                        } else {
                            onReady()
                        }
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "일기 작성 준비에 실패했습니다.")
            }
        }
    }

    fun start() {
        if (forceResetOnNextStart) {
            forceResetOnNextStart = false
            resetSession()
            return
        }
        sessionId = null
        currentQuestion = null
        _state.value = DiaryWriteUiState.Loading
        _filledCount.value = 0
        _canFinish.value = false
        _isFinishing.value = false
        viewModelScope.launch {
            try {
                val sess = checkinRepository.start(LocalDate.now().toString())
                sessionId = sess.sessionId
                _filledCount.value = sess.turnCount
                updateFinishAvailability(sess.turnCount)
                when (sess.status) {
                    "generated" -> {
                        _canFinish.value = sess.turnCount >= MIN_SLOTS_TO_FINISH
                        _state.value = DiaryWriteUiState.AlreadyDone
                    }
                    else -> {
                        val nextQuestion = runCatching {
                            checkinRepository.nextQuestion(sess.sessionId)
                        }.getOrNull()
                        if (nextQuestion?.type == "finish") {
                            resetSession()
                        } else if (nextQuestion != null) {
                            currentQuestion = nextQuestion
                            _state.value = DiaryWriteUiState.Question(nextQuestion.question.orEmpty())
                        } else {
                            fetchNextQuestion()
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = DiaryWriteUiState.Error(e.message ?: "네트워크 오류")
            }
        }
    }

    fun resetSession() {
        sessionId = null
        currentQuestion = null
        _state.value = DiaryWriteUiState.Loading
        _filledCount.value = 0
        _canFinish.value = false
        _isFinishing.value = false
        viewModelScope.launch {
            try {
                val sess = checkinRepository.start(
                    dateLocal = LocalDate.now().toString(),
                    forceNew = true,
                )
                sessionId = sess.sessionId
                _filledCount.value = sess.turnCount
                updateFinishAvailability(sess.turnCount)
                fetchNextQuestion()
            } catch (e: Exception) {
                _state.value = DiaryWriteUiState.Error(e.message ?: "세션 초기화에 실패했습니다.")
            }
        }
    }

    fun advance() {
        advanceWithAnswer("넘어가기")
    }

    fun advanceWithAnswer(text: String) {
        if (_isFinishing.value) return
        val sid = sessionId ?: return
        val q   = currentQuestion ?: return
        viewModelScope.launch {
            _state.value = DiaryWriteUiState.Loading
            try {
                val res = checkinRepository.submitAnswer(userId, sid, q, mapOf("text" to text))
                _filledCount.value = res.filledCount
                updateFinishAvailability(res.filledCount)
                if (res.status == "completed") {
                    finishInternal(sid)
                    return@launch
                }
            } catch (_: Exception) {
                updateFinishAvailability(_filledCount.value)
            }
            fetchNextQuestion()
        }
    }

    fun finish() {
        if (
            _state.value is DiaryWriteUiState.Loading ||
            _state.value is DiaryWriteUiState.Done ||
            _isFinishing.value ||
            !_canFinish.value
        ) return
        val sid = sessionId ?: return
        viewModelScope.launch {
            finishInternal(sid)
        }
    }

    fun skip() {
        if (_isFinishing.value) return
        viewModelScope.launch {
            fetchNextQuestion()
        }
    }

    private suspend fun fetchNextQuestion() {
        val sid = sessionId ?: return
        _state.value = DiaryWriteUiState.Loading
        try {
            val q = checkinRepository.nextQuestion(sid)
            if (q.type == "finish") {
                markReadyToFinish(q.question)
                return
            }
            currentQuestion = q
            updateFinishAvailability(_filledCount.value)
            val text = q.question ?: "질문을 불러오는 중..."
            _state.value = DiaryWriteUiState.Question(text)
        } catch (e: Exception) {
            _state.value = DiaryWriteUiState.Error(e.message ?: "질문 로딩 실패")
        }
    }

    private fun markReadyToFinish(question: String? = null) {
        updateFinishAvailability(_filledCount.value)
        _state.value = DiaryWriteUiState.Question(
            question ?: "질문을 모두 확인했어요. 완료 버튼으로 결과 페이지를 볼 수 있어요.",
        )
    }

    private fun updateFinishAvailability(filledCount: Int) {
        _canFinish.value = filledCount >= MIN_SLOTS_TO_FINISH
    }

    private suspend fun finishInternal(sessionId: String) {
        _isFinishing.value = true
        try {
            val res = checkinRepository.finish(sessionId)
            _state.value = DiaryWriteUiState.Done(res)
        } catch (e: Exception) {
            _isFinishing.value = false
            _state.value = DiaryWriteUiState.Error(e.message ?: "일기 생성에 실패했습니다.")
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
    private val diaryRepository: DiaryRepository,
) : ViewModel() {

    private val _editState = MutableStateFlow<DiaryEditState>(DiaryEditState.Idle)
    val editState: StateFlow<DiaryEditState> = _editState.asStateFlow()

    private val _currentEntry = MutableStateFlow<DiaryEntryRes?>(null)
    val currentEntry: StateFlow<DiaryEntryRes?> = _currentEntry.asStateFlow()

    private val _photos = MutableStateFlow<List<DiaryPhotoRes>>(emptyList())
    val photos: StateFlow<List<DiaryPhotoRes>> = _photos.asStateFlow()

    fun setCurrentEntry(entry: DiaryEntryRes?) {
        _currentEntry.value = entry
        _photos.value = entry?.photos.orEmpty()
    }

    fun loadTodayEntry(onDone: (DiaryEntryRes?) -> Unit = {}) {
        viewModelScope.launch {
            val entry = runCatching { diaryRepository.getTodayEntry() }.getOrNull()
            _currentEntry.value = entry
            onDone(entry)
        }
    }

    fun loadEntryById(
        entryId: String,
        onDone: (DiaryEntryRes?) -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            runCatching { diaryRepository.getEntryById(entryId) }
                .onSuccess { entry ->
                    _currentEntry.value = entry
                    _photos.value = entry.photos
                    onDone(entry)
                }
                .onFailure { e ->
                    _currentEntry.value = null
                    onError(e.message ?: "일기 조회에 실패했습니다.")
                    onDone(null)
                }
        }
    }

    fun loadLatestEntry(onDone: (DiaryEntryRes?) -> Unit = {}) {
        viewModelScope.launch {
            val entry = diaryRepository.findLatestEntry()
            _currentEntry.value = entry
            _photos.value = entry?.photos.orEmpty()
            onDone(entry)
        }
    }

    fun resolveEntry(entryId: String, onDone: (DiaryEntryRes?) -> Unit = {}) {
        viewModelScope.launch {
            val entry = runCatching { diaryRepository.getEntryById(entryId) }.getOrNull()
                ?: runCatching { diaryRepository.getTodayEntry() }.getOrNull()
            _currentEntry.value = entry
            _photos.value = entry?.photos.orEmpty()
            onDone(entry)
        }
    }

    fun editDiary(entryId: String, req: DiaryEditReq) {
        viewModelScope.launch {
            _editState.value = DiaryEditState.Loading
            try {
                val updated = diaryRepository.editDiary(entryId, req)
                _currentEntry.value = updated
                _editState.value = DiaryEditState.Success(updated)
            } catch (e: Exception) {
                _editState.value = DiaryEditState.Error(e.message ?: "수정 실패")
            }
        }
    }

    fun archiveDiary(entryId: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val archived = diaryRepository.archiveDiary(entryId)
                if (archived) {
                    _currentEntry.value = null
                }
                onDone(archived)
            }
            catch (e: Exception) { onDone(false) }
        }
    }

    fun loadPhotos(entryId: String) {
        viewModelScope.launch {
            try {
                val loaded = diaryRepository.getPhotos(entryId)
                _photos.value = loaded
                _currentEntry.value = _currentEntry.value?.copy(photos = loaded)
            } catch (_: Exception) {}
        }
    }

    fun uploadPhoto(entryId: String, file: File, sortOrder: Int = 0) {
        viewModelScope.launch {
            try {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", file.name, requestFile)
                val photo = diaryRepository.uploadPhoto(entryId, part, sortOrder)
                _photos.update { current ->
                    val next = current + photo
                    _currentEntry.value = _currentEntry.value?.copy(photos = next)
                    next
                }
            } catch (_: Exception) {}
        }
    }

    fun deletePhoto(entryId: String, photoId: String) {
        viewModelScope.launch {
            try {
                diaryRepository.deletePhoto(entryId, photoId)
                _photos.update { current ->
                    val next = current.filter { it.photoId != photoId }
                    _currentEntry.value = _currentEntry.value?.copy(photos = next)
                    next
                }
            } catch (_: Exception) {}
        }
    }

    fun movePhoto(photoId: String, direction: Int) {
        val current = _photos.value.toMutableList()
        val index = current.indexOfFirst { it.photoId == photoId }
        if (index == -1) return

        val target = index + direction
        if (target !in current.indices) return

        val item = current.removeAt(index)
        current.add(target, item)
        _photos.value = current
        _currentEntry.value = _currentEntry.value?.copy(photos = current)
    }

    fun saveDiaryWithPhotos(
        entryId: String,
        title: String?,
        body: String?,
        photoLayouts: List<DiaryPhotoOrderReq>? = null,
    ) {
        val orderedPhotos = photoLayouts ?: _photos.value.mapIndexed { index, photo ->
            DiaryPhotoOrderReq(
                photoId = photo.photoId.toIntOrNull() ?: 0,
                displayOrder = index + 1,
                positionX = photo.positionX,
                positionY = photo.positionY,
            )
        }

        val req = DiaryEditReq(
            title = title,
            body = body,
            photos = orderedPhotos,
        )

        viewModelScope.launch {
            _editState.value = DiaryEditState.Loading
            try {
                val updated = diaryRepository.editDiary(entryId, req)
                _currentEntry.value = updated
                _photos.value = updated.photos
                _editState.value = DiaryEditState.Success(updated)
            } catch (e: Exception) {
                _editState.value = DiaryEditState.Error(e.message ?: "수정 실패")
            }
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
    private val feedbackRepository: FeedbackRepository,
    private val userId: String,
) : ViewModel() {

    private val _state = MutableStateFlow<FeedbackUiState>(FeedbackUiState.Loading)
    val state: StateFlow<FeedbackUiState> = _state.asStateFlow()
    private val _pendingRating = MutableStateFlow(false)
    val pendingRating: StateFlow<Boolean> = _pendingRating.asStateFlow()
    private val _pendingRecId = MutableStateFlow<Int?>(null)
    val pendingRecId: StateFlow<Int?> = _pendingRecId.asStateFlow()

    private var currentRecId: Int? = null

    fun load() {
        viewModelScope.launch {
            _state.value = FeedbackUiState.Loading
            try {
                val res = feedbackRepository.loadToday()
                val pending = feedbackRepository.loadPending()
                currentRecId = res.recId
                _pendingRating.value = pending.pending
                _pendingRecId.value = pending.yesterdayRecId
                _state.value = FeedbackUiState.Ready(res)
            } catch (e: Exception) {
                _state.value = FeedbackUiState.Error(e.message ?: "피드백 로딩 실패")
            }
        }
    }

    fun onItemChosen(itemId: String) {
        val recId = currentRecId ?: return
        viewModelScope.launch {
            feedbackRepository.trackItemChosen(userId, recId.toString(), itemId)
        }
    }

    fun submitRating(itemId: String, rating: Int) {
        val recId = currentRecId ?: return
        viewModelScope.launch {
            feedbackRepository.submitRating(userId, recId, rating)
            _pendingRating.value = false
            _pendingRecId.value = null
        }
    }

    fun onItemCompleted(itemId: String, moodAfter: Map<String, Double>?) {
        viewModelScope.launch {
            feedbackRepository.completeItem(userId, itemId, moodAfter)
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

class InsightViewModel(
    private val insightRepository: InsightRepository,
) : ViewModel() {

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
                _state.value = InsightUiState.Ready(insightRepository.loadGraph(range))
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
    private val calendarRepository: CalendarRepository,
) : ViewModel() {

    private val _month    = MutableStateFlow(YearMonth.now())
    private val _entries  = MutableStateFlow<List<CalendarItem>>(emptyList())
    private val _dayState = MutableStateFlow<CalendarDayState>(CalendarDayState.Idle)
    private val _events   = MutableStateFlow<List<CalendarEventRes>>(emptyList())
    private val initialHolidayNames = calendarRepository.getHolidayInfo(YearMonth.now())
    private val _holidayDates = MutableStateFlow<Set<String>>(initialHolidayNames.keys)
    private val _holidayNames = MutableStateFlow<Map<String, String>>(initialHolidayNames)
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
            val monthData = calendarRepository.loadMonth(_month.value)
            _entries.value = monthData.entries
            _holidayNames.value = monthData.holidayNames
            _holidayDates.value = monthData.holidayNames.keys
        }
    }

    fun selectDay(date: String) {
        viewModelScope.launch {
            _dayState.value = CalendarDayState.Loading
            try {
                val dayRes = calendarRepository.loadDay(date)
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
            val success = calendarRepository.createEvent(req)
            selectedDate = req.dateLocal
            if (success) {
                loadMonth()
            }
            refreshSelectedDay()
            onDone(success)
        }
    }

    fun updateEvent(eventId: String, req: CalendarEventReq, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            calendarRepository.updateEvent(eventId, req)
                .onSuccess { ev ->
                    _events.value = _events.value.map { if (it.eventId == eventId) ev else it }
                    loadMonth()
                    refreshSelectedDay()
                    onDone(true)
                }
                .onFailure {
                    onDone(false)
                }
        }
    }

    fun deleteEvent(eventId: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val deleted = calendarRepository.deleteEvent(eventId)
            if (deleted) {
                _events.value = _events.value.filter { it.eventId != eventId }
                loadMonth()
                refreshSelectedDay()
            }
            onDone(deleted)
        }
    }

    private fun refreshSelectedDay() {
        selectedDate?.let { selectDay(it) }
    }
}
