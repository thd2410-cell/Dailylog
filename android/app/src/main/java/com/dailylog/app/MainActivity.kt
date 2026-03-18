package com.dailylog.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.ProfileRes
import com.dailylog.data.repository.AuthRepository
import com.dailylog.data.repository.CalendarRepository
import com.dailylog.data.repository.CheckinRepository
import com.dailylog.data.repository.DiaryRepository
import com.dailylog.data.repository.FeedbackRepository
import com.dailylog.data.repository.InsightRepository
import com.dailylog.data.repository.ProfileGraphRepository
import com.dailylog.data.repository.ProfileRepository
import com.dailylog.data.repository.SessionRepository
import com.dailylog.ui.AuthUiState
import com.dailylog.ui.AuthViewModel
import com.dailylog.ui.AuthViewModelFactory
import com.dailylog.ui.CalendarViewModel
import com.dailylog.ui.CalendarViewModelFactory
import com.dailylog.ui.CheckinScreen
import com.dailylog.ui.CheckinUiState
import com.dailylog.ui.CheckinViewModel
import com.dailylog.ui.CheckinViewModelFactory
import com.dailylog.ui.CustomForgotPasswordScreen
import com.dailylog.ui.CustomLoginScreen
import com.dailylog.ui.CustomRegisterScreen
import com.dailylog.ui.FeedbackViewModel
import com.dailylog.ui.FeedbackViewModelFactory
import com.dailylog.ui.OnboardingScreen
import com.dailylog.ui.OnboardingUiState
import com.dailylog.ui.OnboardingViewModel
import com.dailylog.ui.OnboardingViewModelFactory
import com.dailylog.ui.PrevDayCheckDialog
import com.dailylog.ui.PrevDayCheckViewModel
import com.dailylog.ui.PrevDayCheckViewModelFactory
import com.dailylog.ui.ProfileDashboardData
import com.dailylog.ui.ProfileGraphPoint
import com.dailylog.ui.ProfileUiState
import com.dailylog.ui.ProfileViewModel
import com.dailylog.ui.ProfileViewModelFactory
import com.dailylog.ui.DiaryEditState
import com.dailylog.ui.DiaryViewModel
import com.dailylog.ui.DiaryViewModelFactory
import com.dailylog.ui.FeedbackScreen
import com.dailylog.ui.InsightGraphScreen
import com.dailylog.ui.InsightViewModel
import com.dailylog.ui.InsightViewModelFactory
import com.dailylog.ui.screens.CustomCalendarScreen
import com.dailylog.ui.screens.CustomDiaryScreen
import com.dailylog.ui.screens.CustomProfileEditScreen
import com.dailylog.ui.screens.CustomProfileScreen
import com.dailylog.ui.screens.DevHubDestination
import com.dailylog.ui.screens.DevHubScreen
import com.dailylog.ui.screens.DiaryResultScreen
import com.dailylog.ui.screens.DiaryWriteScreen
import com.dailylog.ui.screens.MainRoomHomeScreen
import com.dailylog.ui.screens.MainRoomTutorialScreen
import com.dailylog.ui.screens.RecommendationRatingDialog
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : ComponentActivity() {

    private var micPermissionGranted by mutableStateOf(false)
    private var notifPermissionGranted by mutableStateOf(false)
    private var calendarPermissionGranted by mutableStateOf(false)

    private val requestMicPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            micPermissionGranted = granted
            if (!granted) {
                Toast.makeText(this, "마이크 권한이 없으면 음성 입력을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            notifPermissionGranted = granted
            if (!granted) {
                Toast.makeText(this, "알림 권한이 없으면 푸시 알림을 받을 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestCalendarPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            calendarPermissionGranted =
                result[Manifest.permission.READ_CALENDAR] == true &&
                    result[Manifest.permission.WRITE_CALENDAR] == true
            if (!calendarPermissionGranted) {
                Toast.makeText(this, "캘린더 권한이 없으면 일정 연동을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        micPermissionGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!micPermissionGranted) requestMicPermission.launch(Manifest.permission.RECORD_AUDIO)

        calendarPermissionGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
        if (!calendarPermissionGranted) {
            requestCalendarPermissions.launch(
                arrayOf(
                    Manifest.permission.READ_CALENDAR,
                    Manifest.permission.WRITE_CALENDAR,
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!notifPermissionGranted) requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notifPermissionGranted = true
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DailyLogAppScreen(micPermissionGranted = micPermissionGranted)
                }
            }
        }
    }
}

private enum class AppScreen {
    DEV_HUB, SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, ONBOARDING,
    HOME, HOME_TUTORIAL, CHECKIN, DIARY, DIARY_PREVIEW, DIARY_WRITE, DIARY_RESULT, FEEDBACK, CALENDAR,
    PROFILE, PROFILE_PREVIEW, PROFILE_EDIT, PROFILE_EDIT_PREVIEW, INSIGHT_GRAPH,
}

private fun buildMockProfileDashboard(
    weekStart: LocalDate,
    monthCursor: YearMonth,
    weeklyFilters: List<String>,
    monthlyFilters: List<String>,
): ProfileDashboardData {
    return ProfileDashboardData(
        representativeEmotion = "happy",
        streakDays = 7,
        weeklyTitle = "${weekStart.monthValue}월 ${((weekStart.dayOfMonth + weekStart.withDayOfMonth(1).dayOfWeek.value - 2) / 7) + 1}주차",
        monthlyTitle = "${monthCursor.year}년 ${monthCursor.monthValue}월",
        weeklyPoints = (0..6).map { offset ->
            ProfileGraphPoint(
                date = weekStart.plusDays(offset.toLong()),
                values = mapOf(
                    "happy" to listOf(0.7f, 0.55f, 0.82f, 0.46f, 0.74f, 0.63f, 0.88f)[offset],
                    "joy" to listOf(0.58f, 0.41f, 0.72f, 0.51f, 0.67f, 0.59f, 0.79f)[offset],
                    "ease" to listOf(0.49f, 0.62f, 0.45f, 0.71f, 0.57f, 0.77f, 0.61f)[offset],
                    "sad" to listOf(0.18f, 0.24f, 0.12f, 0.31f, 0.17f, 0.22f, 0.15f)[offset],
                    "angry" to listOf(0.08f, 0.11f, 0.05f, 0.13f, 0.09f, 0.07f, 0.06f)[offset],
                    "surprised" to listOf(0.22f, 0.19f, 0.26f, 0.21f, 0.29f, 0.18f, 0.24f)[offset],
                    "fearful" to listOf(0.1f, 0.09f, 0.07f, 0.14f, 0.08f, 0.13f, 0.1f)[offset],
                    "disgust" to listOf(0.03f, 0.05f, 0.02f, 0.06f, 0.04f, 0.03f, 0.02f)[offset],
                    "stability" to listOf(0.61f, 0.66f, 0.58f, 0.69f, 0.63f, 0.74f, 0.67f)[offset],
                    "achievement" to listOf(0.52f, 0.49f, 0.71f, 0.46f, 0.64f, 0.57f, 0.76f)[offset],
                    "energy" to listOf(0.55f, 0.44f, 0.68f, 0.48f, 0.72f, 0.59f, 0.74f)[offset],
                    "connection" to listOf(0.47f, 0.39f, 0.63f, 0.41f, 0.58f, 0.52f, 0.69f)[offset],
                )
            )
        },
        monthlyPoints = (1..monthCursor.lengthOfMonth()).map { day ->
            val base = (((day % 6) + 3) / 10f).coerceIn(0.25f, 0.9f)
            ProfileGraphPoint(
                date = monthCursor.atDay(day),
                values = mapOf(
                    "happy" to base,
                    "joy" to (base - 0.08f).coerceAtLeast(0.2f),
                    "ease" to (0.95f - base / 2f).coerceIn(0.2f, 0.9f),
                    "sad" to (0.45f - base / 3f).coerceIn(0.05f, 0.4f),
                    "angry" to (0.25f - base / 4f).coerceIn(0.03f, 0.22f),
                    "surprised" to (base - 0.18f).coerceIn(0.1f, 0.7f),
                    "fearful" to (0.3f - base / 5f).coerceIn(0.04f, 0.22f),
                    "disgust" to (0.12f - base / 8f).coerceIn(0.01f, 0.1f),
                    "stability" to (0.88f - base / 3f).coerceIn(0.3f, 0.9f),
                    "achievement" to (base - 0.04f).coerceIn(0.2f, 0.9f),
                    "energy" to (base + 0.02f).coerceIn(0.2f, 0.92f),
                    "connection" to (base - 0.1f).coerceIn(0.18f, 0.8f),
                )
            )
        },
        weeklyFilters = weeklyFilters,
        monthlyFilters = monthlyFilters,
    )
}

private fun toggleMockFilter(current: List<String>, key: String): List<String> {
    if (key in current) return current - key
    if (current.size >= 3) return current
    return current + key
}

private fun sampleDiaryEntry(): DiaryEntryRes {
    return DiaryEntryRes(
        entryId = "sample-entry",
        title = "샘플 일기",
        content = "임시 페이지 확인용 일기입니다.",
        tags = listOf("샘플", "테스트"),
        dominantEmotion = "happiness",
        ekmanEmotions = mapOf("happiness" to 0.8, "neutral" to 0.2),
        wellnessMetrics = mapOf(
            "stability" to 0.72,
            "achievement" to 0.61,
            "energy" to 0.55,
            "connection" to 0.58,
            "joy" to 0.76,
            "ease" to 0.69,
        ),
        highlights = listOf("메인 화면 확인", "레이아웃 점검"),
        challenges = listOf("임시 허브 구성"),
        tomorrowAction = mapOf("text" to "원래 시작 흐름으로 복구하기"),
        createdAt = "2026-03-15T09:00:00",
        updatedAt = "2026-03-15T09:00:00",
    )
}

private fun mockProfileState(): ProfileUiState {
    return ProfileUiState.Ready(
        ProfileRes(
            userId = "mock-user",
            username = "mock_profile",
            nickname = "김싸피",
            name = "김싸피",
            gender = "여성",
            birthDate = "2000-01-01",
            job = "대학생",
            region = "서울",
            createdAt = "2026-03-17T09:00:00",
            purposes = listOf("꾸준히 기록하기"),
            interests = listOf("독서", "산책"),
        )
    )
}

private data class AppDependencies(
    val sessionStore: SessionStore,
    val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository,
    private val calendarRepository: CalendarRepository,
    private val checkinRepository: CheckinRepository,
    private val diaryRepository: DiaryRepository,
    private val feedbackRepository: FeedbackRepository,
    private val insightRepository: InsightRepository,
    private val profileRepository: ProfileRepository,
    private val profileGraphRepository: ProfileGraphRepository,
    val sttManager: SttManager,
    val ttsManager: TtsManager,
) {
    val authFactory: AuthViewModelFactory
        get() = AuthViewModelFactory(authRepository)

    val onboardingFactory: OnboardingViewModelFactory
        get() = OnboardingViewModelFactory(authRepository)

    val calendarFactory: CalendarViewModelFactory
        get() = CalendarViewModelFactory(calendarRepository)

    val prevDayCheckFactory: PrevDayCheckViewModelFactory
        get() = PrevDayCheckViewModelFactory(checkinRepository)

    val diaryFactory: DiaryViewModelFactory
        get() = DiaryViewModelFactory(diaryRepository)

    val insightFactory: InsightViewModelFactory
        get() = InsightViewModelFactory(insightRepository)

    val profileFactory: ProfileViewModelFactory
        get() = ProfileViewModelFactory(profileRepository, profileGraphRepository)

    fun checkinFactory(userId: String): CheckinViewModelFactory {
        return CheckinViewModelFactory(checkinRepository, userId)
    }

    fun feedbackFactory(userId: String): FeedbackViewModelFactory {
        return FeedbackViewModelFactory(feedbackRepository, userId)
    }
}

@Composable
private fun rememberAppDependencies(): AppDependencies {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionStore = remember { SessionStore(context) }
    val sessionRepository = remember { SessionRepository(sessionStore) }
    val api = remember { RetrofitProvider.get(context) }
    val authRepository = remember(api, sessionRepository) { AuthRepository(api, sessionRepository) }
    val calendarRepository = remember(api, context) { CalendarRepository(api, context) }
    val checkinRepository = remember(api, context) { CheckinRepository(api, context) }
    val diaryRepository = remember(api) { DiaryRepository(api) }
    val feedbackRepository = remember(api, context) { FeedbackRepository(api, context) }
    val insightRepository = remember(api) { InsightRepository(api) }
    val profileRepository = remember(api, sessionRepository) { ProfileRepository(api, sessionRepository) }
    val profileGraphRepository = remember(api) { ProfileGraphRepository(api) }
    val sttManager = remember { SttManager(context) }
    val ttsManager = remember { TtsManager(context) }

    return remember(
        sessionStore,
        sessionRepository,
        authRepository,
        calendarRepository,
        checkinRepository,
        diaryRepository,
        feedbackRepository,
        insightRepository,
        profileRepository,
        profileGraphRepository,
        sttManager,
        ttsManager,
    ) {
        AppDependencies(
            sessionStore = sessionStore,
            sessionRepository = sessionRepository,
            authRepository = authRepository,
            calendarRepository = calendarRepository,
            checkinRepository = checkinRepository,
            diaryRepository = diaryRepository,
            feedbackRepository = feedbackRepository,
            insightRepository = insightRepository,
            profileRepository = profileRepository,
            profileGraphRepository = profileGraphRepository,
            sttManager = sttManager,
            ttsManager = ttsManager,
        )
    }
}

@Composable
private fun ProfilePreviewRoute(onScreen: (AppScreen) -> Unit) {
    var mockWeekStart by remember { mutableStateOf(LocalDate.of(2026, 3, 16)) }
    var mockMonthCursor by remember { mutableStateOf(YearMonth.of(2026, 3)) }
    var mockWeeklyFilters by remember { mutableStateOf(listOf("happy", "joy", "ease")) }
    var mockMonthlyFilters by remember { mutableStateOf(listOf("happy", "joy", "ease")) }
    val dashboard = remember(mockWeekStart, mockMonthCursor, mockWeeklyFilters, mockMonthlyFilters) {
        buildMockProfileDashboard(
            weekStart = mockWeekStart,
            monthCursor = mockMonthCursor,
            weeklyFilters = mockWeeklyFilters,
            monthlyFilters = mockMonthlyFilters,
        )
    }

    CustomProfileScreen(
        profileState = mockProfileState(),
        dashboard = dashboard,
        updating = false,
        onOpenEdit = { onScreen(AppScreen.PROFILE_EDIT_PREVIEW) },
        onToggleWeeklyFilter = { key -> mockWeeklyFilters = toggleMockFilter(mockWeeklyFilters, key) },
        onToggleMonthlyFilter = { key -> mockMonthlyFilters = toggleMockFilter(mockMonthlyFilters, key) },
        onPrevWeek = { mockWeekStart = mockWeekStart.minusWeeks(1) },
        onNextWeek = { mockWeekStart = mockWeekStart.plusWeeks(1) },
        onPrevMonth = { mockMonthCursor = mockMonthCursor.minusMonths(1) },
        onNextMonth = { mockMonthCursor = mockMonthCursor.plusMonths(1) },
        onBack = { onScreen(AppScreen.DEV_HUB) },
    )
}

@Composable
private fun ProfileEditPreviewRoute(onScreen: (AppScreen) -> Unit) {
    CustomProfileEditScreen(
        profileState = mockProfileState(),
        updating = false,
        onSaveProfile = { _, _, _ -> },
        onChangePassword = { _, _, onDone -> onDone(true, "목업 모드") },
        onBack = { onScreen(AppScreen.PROFILE_PREVIEW) },
    )
}

@Composable
private fun DailyLogAppScreen(micPermissionGranted: Boolean) {
    val dependencies = rememberAppDependencies()

    var screen by remember { mutableStateOf(AppScreen.DEV_HUB) }
    var userId by remember { mutableStateOf<String?>(null) }
    var pendingOnboardingPurpose by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            dependencies.sttManager.destroy()
            dependencies.ttsManager.destroy()
        }
    }

    if (screen == AppScreen.SPLASH) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val authVm: AuthViewModel = viewModel(factory = dependencies.authFactory)
    val authState by authVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            userId = dependencies.sessionStore.userId()
            authVm.resetState()
            screen = if (!dependencies.sessionStore.onboardingDone()) AppScreen.ONBOARDING else AppScreen.HOME
        }
    }

    when (screen) {
        AppScreen.DEV_HUB -> DevHubScreen(
            destinations = listOf(
                DevHubDestination("로그인") { screen = AppScreen.LOGIN },
                DevHubDestination("회원가입") { screen = AppScreen.REGISTER },
                DevHubDestination("비밀번호 찾기") { screen = AppScreen.FORGOT_PASSWORD },
                DevHubDestination("온보딩") { screen = AppScreen.ONBOARDING },
                DevHubDestination("홈") { screen = AppScreen.HOME },
                DevHubDestination("체크인") { screen = AppScreen.CHECKIN },
                DevHubDestination("일기 보기") { screen = AppScreen.DIARY_PREVIEW },
                DevHubDestination("일기 작성") { screen = AppScreen.DIARY_WRITE },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("피드백") { screen = AppScreen.FEEDBACK },
                DevHubDestination("캘린더") { screen = AppScreen.CALENDAR },
                DevHubDestination("프로필") { screen = AppScreen.PROFILE_PREVIEW },
                DevHubDestination("인사이트 그래프") { screen = AppScreen.INSIGHT_GRAPH },
            ),
        )

        AppScreen.LOGIN -> CustomLoginScreen(
            state = authState,
            onLogin = { username, pw -> authVm.login(username, pw) },
            onRegister = { authVm.resetState(); screen = AppScreen.REGISTER },
            onForgotPassword = { authVm.resetState(); screen = AppScreen.FORGOT_PASSWORD },
        )

        AppScreen.REGISTER -> CustomRegisterScreen(
            state = authState,
            onRegister = { req, purpose ->
                pendingOnboardingPurpose = purpose
                authVm.register(req)
            },
            onBack = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        AppScreen.FORGOT_PASSWORD -> CustomForgotPasswordScreen(
            state = authState,
            onSubmit = { email, onResult -> authVm.forgotPassword(email, onResult) },
            onBack = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        AppScreen.ONBOARDING -> {
            val onboardingVm: OnboardingViewModel = viewModel(
                factory = dependencies.onboardingFactory
            )
            val onboardingState by onboardingVm.state.collectAsStateWithLifecycle()

            LaunchedEffect(onboardingState) {
                if (onboardingState is OnboardingUiState.Done) screen = AppScreen.HOME
            }

            OnboardingScreen(
                initialPurpose = pendingOnboardingPurpose,
                state = onboardingState,
                onSubmit = { purposes, interests ->
                    pendingOnboardingPurpose = null
                    onboardingVm.submit(purposes, interests)
                },
            )
        }

        AppScreen.DIARY_PREVIEW -> CustomDiaryScreen(
            entry = sampleDiaryEntry(),
            onBack = { screen = AppScreen.DEV_HUB },
            onAddSchedule = { screen = AppScreen.CALENDAR },
            onEdit = {},
            onArchive = {},
            diaryEditState = DiaryEditState.Idle,
        )

        AppScreen.PROFILE_PREVIEW -> ProfilePreviewRoute(onScreen = { screen = it })

        AppScreen.PROFILE_EDIT_PREVIEW -> ProfileEditPreviewRoute(onScreen = { screen = it })

        AppScreen.SPLASH -> Unit

        else -> MainContent(
            screen = screen,
            onScreen = { screen = it },
            userId = userId.orEmpty(),
            dependencies = dependencies,
            sttManager = dependencies.sttManager,
            ttsManager = dependencies.ttsManager,
            micPermGranted = micPermissionGranted,
        )
    }
}

@Composable
private fun MainContent(
    screen: AppScreen,
    onScreen: (AppScreen) -> Unit,
    userId: String,
    dependencies: AppDependencies,
    sttManager: SttManager,
    ttsManager: TtsManager,
    micPermGranted: Boolean,
) {
    val checkinVm: CheckinViewModel = viewModel(factory = dependencies.checkinFactory(userId))
    val feedbackVm: FeedbackViewModel = viewModel(factory = dependencies.feedbackFactory(userId))
    val calendarVm: CalendarViewModel = viewModel(factory = dependencies.calendarFactory)
    val profileVm: ProfileViewModel = viewModel(factory = dependencies.profileFactory)
    val prevDayVm: PrevDayCheckViewModel = viewModel(factory = dependencies.prevDayCheckFactory)
    val diaryVm: DiaryViewModel = viewModel(factory = dependencies.diaryFactory)
    val insightVm: InsightViewModel = viewModel(factory = dependencies.insightFactory)

    val checkinState by checkinVm.state.collectAsStateWithLifecycle()
    val filledSlots by checkinVm.filledSlots.collectAsStateWithLifecycle()
    val feedbackState by feedbackVm.state.collectAsStateWithLifecycle()
    val calMonth by calendarVm.month.collectAsStateWithLifecycle()
    val calEntries by calendarVm.entries.collectAsStateWithLifecycle()
    val calDayState by calendarVm.dayState.collectAsStateWithLifecycle()
    val calHolidayDates by calendarVm.holidayDates.collectAsStateWithLifecycle()
    val calHolidayNames by calendarVm.holidayNames.collectAsStateWithLifecycle()
    val profileState by profileVm.state.collectAsStateWithLifecycle()
    val profileDashboard by profileVm.dashboard.collectAsStateWithLifecycle()
    val updating by profileVm.updating.collectAsStateWithLifecycle()
    val prevDayState by prevDayVm.state.collectAsStateWithLifecycle()
    val diaryEditState by diaryVm.editState.collectAsStateWithLifecycle()
    val currentDiaryEntry by diaryVm.currentEntry.collectAsStateWithLifecycle()
    val insightState by insightVm.state.collectAsStateWithLifecycle()
    val insightRange by insightVm.range.collectAsStateWithLifecycle()
    val insightAxis by insightVm.selectedAxis.collectAsStateWithLifecycle()
    var showTempRecommendationRating by remember { mutableStateOf(false) }

    LaunchedEffect(screen) {
        if (screen == AppScreen.HOME) prevDayVm.check()
    }

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            diaryVm.loadTodayEntry()
        }
    }

    LaunchedEffect(checkinState) {
        val state = checkinState
        if (state is CheckinUiState.DiaryReady) {
            diaryVm.resolveEntry(state.res.entryId) { entry ->
                if (entry != null) onScreen(AppScreen.DIARY)
            }
        }
    }

    LaunchedEffect(screen) {
        if (screen == AppScreen.FEEDBACK) feedbackVm.load()
    }

    PrevDayCheckDialog(
        state = prevDayState,
        onDismiss = { prevDayVm.dismiss() },
    )

    if (showTempRecommendationRating) {
        RecommendationRatingDialog(
            onSubmit = { _ -> showTempRecommendationRating = false },
        )
    }

    when (screen) {
        AppScreen.HOME -> MainRoomHomeScreen(
            todayEntry = currentDiaryEntry,
            onViewProfile = { onScreen(AppScreen.PROFILE) },
            onViewTutorial = { onScreen(AppScreen.HOME_TUTORIAL) },
            onOpenTempPage = { onScreen(AppScreen.DEV_HUB) },
            onOpenRecommendationRating = { showTempRecommendationRating = true },
            onStartCheckIn = { onScreen(AppScreen.DIARY_WRITE) },
            onViewDiary = {
                diaryVm.loadLatestEntry { entry ->
                    if (entry != null) onScreen(AppScreen.DIARY)
                }
            },
            onViewCalendar = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.HOME_TUTORIAL -> MainRoomTutorialScreen(
            onClose = { onScreen(AppScreen.HOME) },
        )

        AppScreen.CHECKIN -> CheckinScreen(
            state = checkinState,
            filledSlots = filledSlots,
            sttEnabled = micPermGranted,
            sttManager = sttManager,
            ttsManager = ttsManager,
            onAnswer = { payload -> checkinVm.submitAnswer(payload) },
            onRetry = { checkinVm.retry() },
            onBack = { onScreen(AppScreen.HOME) },
            onGenerateDiary = { checkinVm.generateDiaryNow() },
        )

        AppScreen.DIARY -> {
            val entry = currentDiaryEntry
            if (entry != null) {
                CustomDiaryScreen(
                    entry = entry,
                    onBack = { onScreen(AppScreen.HOME) },
                    onAddSchedule = { onScreen(AppScreen.CALENDAR) },
                    onEdit = { req -> diaryVm.editDiary(entry.entryId, req) },
                    onArchive = { diaryVm.archiveDiary(entry.entryId) { ok ->
                        if (ok) onScreen(AppScreen.HOME)
                    } },
                    diaryEditState = diaryEditState,
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        AppScreen.DIARY_WRITE -> DiaryWriteScreen(
            onBack = { onScreen(AppScreen.DEV_HUB) },
            onDone = { onScreen(AppScreen.DIARY_RESULT) },
        )

        AppScreen.DIARY_RESULT -> DiaryResultScreen(
            onHome = { onScreen(AppScreen.HOME) },
            onCalendar = {
                val baseDate = currentDiaryEntry?.createdAt?.take(10)
                val nextDate = runCatching {
                    LocalDate.parse(baseDate).plusDays(1).toString()
                }.getOrElse {
                    LocalDate.now().plusDays(1).toString()
                }
                calendarVm.openDate(nextDate)
                onScreen(AppScreen.CALENDAR)
            },
            onGraph = { onScreen(AppScreen.INSIGHT_GRAPH) },
            onAttachPhoto = { file ->
                val entry = currentDiaryEntry
                if (entry != null) {
                    diaryVm.uploadPhoto(entry.entryId, file)
                }
            },
        )

        AppScreen.FEEDBACK -> FeedbackScreen(
            state = feedbackState,
            onItemChosen = { itemId -> feedbackVm.onItemChosen(itemId) },
            onRating = { itemId, rating -> feedbackVm.submitRating(itemId, rating) },
            onComplete = { itemId, moodAfter -> feedbackVm.onItemCompleted(itemId, moodAfter) },
            onRetry = { feedbackVm.retry() },
            onBack = { onScreen(AppScreen.HOME) },
            onSchedule = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.CALENDAR -> CustomCalendarScreen(
            month = calMonth,
            entries = calEntries,
            holidayDates = calHolidayDates,
            holidayNames = calHolidayNames,
            dayState = calDayState,
            onPrev = { calendarVm.prevMonth() },
            onNext = { calendarVm.nextMonth() },
            onDay = { d -> calendarVm.selectDay(d) },
            onViewEntry = { id ->
                diaryVm.loadEntryById(id) { entry ->
                    if (entry != null) onScreen(AppScreen.DIARY)
                }
            },
            onWriteDiary = { onScreen(AppScreen.DIARY_WRITE) },
            onCreateEvent = { req -> calendarVm.createEvent(req) },
            onDeleteEvent = { id -> calendarVm.deleteEvent(id) },
            onBack = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE -> CustomProfileScreen(
            profileState = profileState,
            dashboard = profileDashboard,
            updating = updating,
            onOpenEdit = { onScreen(AppScreen.PROFILE_EDIT) },
            onToggleWeeklyFilter = profileVm::toggleWeeklyFilter,
            onToggleMonthlyFilter = profileVm::toggleMonthlyFilter,
            onPrevWeek = profileVm::prevWeek,
            onNextWeek = profileVm::nextWeek,
            onPrevMonth = profileVm::prevMonth,
            onNextMonth = profileVm::nextMonth,
            onBack = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE_EDIT -> CustomProfileEditScreen(
            profileState = profileState,
            updating = updating,
            onSaveProfile = { nickname, job, region ->
                profileVm.updateProfile(nickname, null, null, job, region) { _ -> }
            },
            onChangePassword = { cur, new, onDone ->
                profileVm.changePassword(cur, new, onDone)
            },
            onBack = { onScreen(AppScreen.PROFILE) },
        )

        AppScreen.INSIGHT_GRAPH -> InsightGraphScreen(
            state = insightState,
            range = insightRange,
            selectedAxis = insightAxis,
            onRangeChange = { range -> insightVm.load(range) },
            onAxisChange = { axis -> insightVm.setAxis(axis) },
            onBack = { onScreen(AppScreen.HOME) },
        )

        else -> Unit
    }
}
