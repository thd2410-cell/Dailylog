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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.*
import com.dailylog.ui.screens.CustomCalendarScreen
import com.dailylog.ui.screens.CustomDiaryScreen
import com.dailylog.ui.screens.DevHubDestination
import com.dailylog.ui.screens.DevHubScreen
import com.dailylog.ui.screens.DiaryResultScreen
import com.dailylog.ui.screens.DiaryWriteScreen
import com.dailylog.ui.screens.MainRoomHomeScreen
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class MainActivity : ComponentActivity() {

    private var micPermissionGranted by mutableStateOf(false)
    private var notifPermissionGranted by mutableStateOf(false)
    private var calendarPermissionGranted by mutableStateOf(false)

    private val requestMicPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            micPermissionGranted = granted
            if (!granted) Toast.makeText(this, "마이크 권한이 없으면 음성 입력을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
        }

    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            notifPermissionGranted = granted
            if (!granted) Toast.makeText(this, "알림 권한이 없으면 푸시 알림을 받을 수 없습니다.", Toast.LENGTH_SHORT).show()
        }

    private val requestCalendarPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            calendarPermissionGranted =
                result[Manifest.permission.READ_CALENDAR] == true &&
                result[Manifest.permission.WRITE_CALENDAR] == true
            if (!calendarPermissionGranted) {
                Toast.makeText(this, "??? ??? ??? ?? ???? ???? ? ????.", Toast.LENGTH_SHORT).show()
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        micPermissionGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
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

        // us-f-004: Android 13+ 푸시 알림 권한
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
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
    HOME, CHECKIN, DIARY, DIARY_WRITE, DIARY_RESULT, FEEDBACK, CALENDAR, PROFILE, INSIGHT_GRAPH,
}

@Composable
private fun DailyLogAppScreen(micPermissionGranted: Boolean) {
    val context      = androidx.compose.ui.platform.LocalContext.current
    val scope        = rememberCoroutineScope()
    val sessionStore = remember { SessionStore(context) }
    val api          = remember { RetrofitProvider.get(context) }
    val sttManager   = remember { SttManager(context) }
    val ttsManager   = remember { TtsManager(context) }

    var screen      by remember { mutableStateOf(AppScreen.DEV_HUB) }
    var userId      by remember { mutableStateOf<String?>(null) }
    var todayEntry  by remember { mutableStateOf<DiaryEntryRes?>(null) }
    var activeDiary by remember { mutableStateOf<DiaryEntryRes?>(null) }
    var pendingOnboardingPurpose by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { sttManager.destroy(); ttsManager.destroy() }
    }

    // Splash: 자동 로그인 또는 로그인 화면
    if (screen == AppScreen.SPLASH) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val authVm: AuthViewModel = viewModel(factory = AuthViewModelFactory(api, sessionStore, context))
    val authState by authVm.state.collectAsStateWithLifecycle()

    // 로그인/회원가입 성공 처리
    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            userId     = sessionStore.userId()
            todayEntry = runCatching { RetrofitProvider.get(context).diaryToday() }.getOrNull()
            authVm.resetState()
            screen = if (!sessionStore.onboardingDone()) AppScreen.ONBOARDING else AppScreen.HOME
        }
    }

    val sampleDiaryEntry = remember {
        DiaryEntryRes(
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

    when (screen) {
        AppScreen.DEV_HUB -> DevHubScreen(
            destinations = listOf(
                DevHubDestination("로그인") { screen = AppScreen.LOGIN },
                DevHubDestination("회원가입") { screen = AppScreen.REGISTER },
                DevHubDestination("비밀번호 찾기") { screen = AppScreen.FORGOT_PASSWORD },
                DevHubDestination("온보딩") { screen = AppScreen.ONBOARDING },
                DevHubDestination("홈") { screen = AppScreen.HOME },
                DevHubDestination("체크인") { screen = AppScreen.CHECKIN },
                DevHubDestination("일기 보기") {
                    todayEntry = sampleDiaryEntry
                    activeDiary = sampleDiaryEntry
                    screen = AppScreen.DIARY
                },
                DevHubDestination("일기 작성") { screen = AppScreen.DIARY_WRITE },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("피드백") { screen = AppScreen.FEEDBACK },
                DevHubDestination("캘린더") { screen = AppScreen.CALENDAR },
                DevHubDestination("프로필") { screen = AppScreen.PROFILE },
                DevHubDestination("인사이트 그래프") { screen = AppScreen.INSIGHT_GRAPH },
            ),
        )

        AppScreen.LOGIN -> CustomLoginScreen(
            state            = authState,
            onLogin          = { username, pw -> authVm.login(username, pw) },
            onRegister       = { authVm.resetState(); screen = AppScreen.REGISTER },
            onForgotPassword = { authVm.resetState(); screen = AppScreen.FORGOT_PASSWORD },
        )

        AppScreen.REGISTER -> CustomRegisterScreen(
            state      = authState,
            onRegister = { req, purpose -> pendingOnboardingPurpose = purpose; authVm.register(req) },
            onBack     = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        AppScreen.FORGOT_PASSWORD -> CustomForgotPasswordScreen(
            state           = authState,
            onSubmit        = { email, onResult -> authVm.forgotPassword(email, onResult) },
            onBack          = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        // us-f-003: 온보딩
        AppScreen.ONBOARDING -> {
            val onboardingVm: OnboardingViewModel = viewModel(
                factory = OnboardingViewModelFactory(api, sessionStore)
            )
            val onboardingState by onboardingVm.state.collectAsStateWithLifecycle()

            LaunchedEffect(onboardingState) {
                if (onboardingState is OnboardingUiState.Done) screen = AppScreen.HOME
            }

            OnboardingScreen(
                initialPurpose = pendingOnboardingPurpose,
                state    = onboardingState,
                onSubmit = { purposes, interests -> pendingOnboardingPurpose = null; onboardingVm.submit(purposes, interests) },
            )
        }

        AppScreen.SPLASH -> { /* handled above */ }

        else -> MainContent(
            screen          = screen,
            onScreen        = { screen = it },
            userId          = userId.orEmpty(),
            todayEntry      = todayEntry,
            activeDiary     = activeDiary,
            onActiveDiary   = { activeDiary = it },
            onTodayEntry    = { todayEntry = it },
            sessionStore    = sessionStore,
            api             = api,
            sttManager      = sttManager,
            ttsManager      = ttsManager,
            micPermGranted  = micPermissionGranted,
            context         = context,
        )
    }
}

@Composable
private fun MainContent(
    screen: AppScreen,
    onScreen: (AppScreen) -> Unit,
    userId: String,
    todayEntry: DiaryEntryRes?,
    activeDiary: DiaryEntryRes?,
    onActiveDiary: (DiaryEntryRes?) -> Unit,
    onTodayEntry: (DiaryEntryRes?) -> Unit,
    sessionStore: SessionStore,
    api: ApiService,
    sttManager: SttManager,
    ttsManager: TtsManager,
    micPermGranted: Boolean,
    context: android.content.Context,
) {
    val scope = rememberCoroutineScope()

    val checkinVm: CheckinViewModel         = viewModel(factory = CheckinViewModelFactory(api, userId, context))
    val feedbackVm: FeedbackViewModel       = viewModel(factory = FeedbackViewModelFactory(api, userId, context))
    val calendarVm: CalendarViewModel       = viewModel(factory = CalendarViewModelFactory(api, context))
    val profileVm: ProfileViewModel         = viewModel(factory = ProfileViewModelFactory(api, sessionStore))
    val prevDayVm: PrevDayCheckViewModel    = viewModel(factory = PrevDayCheckViewModelFactory(api))
    val diaryVm: DiaryViewModel             = viewModel(factory = DiaryViewModelFactory(api, context))
    val insightVm: InsightViewModel         = viewModel(factory = InsightViewModelFactory(api))

    val checkinState     by checkinVm.state.collectAsStateWithLifecycle()
    val filledSlots      by checkinVm.filledSlots.collectAsStateWithLifecycle()
    val canGenerateDiary by checkinVm.canGenerateDiary.collectAsStateWithLifecycle()
    val feedbackState    by feedbackVm.state.collectAsStateWithLifecycle()
    val calMonth         by calendarVm.month.collectAsStateWithLifecycle()
    val calEntries       by calendarVm.entries.collectAsStateWithLifecycle()
    val calDayState      by calendarVm.dayState.collectAsStateWithLifecycle()
    val calHolidayDates  by calendarVm.holidayDates.collectAsStateWithLifecycle()
    val calHolidayNames  by calendarVm.holidayNames.collectAsStateWithLifecycle()
    val profileState     by profileVm.state.collectAsStateWithLifecycle()
    val updating         by profileVm.updating.collectAsStateWithLifecycle()
    val prevDayState     by prevDayVm.state.collectAsStateWithLifecycle()
    val diaryEditState   by diaryVm.editState.collectAsStateWithLifecycle()
    val insightState     by insightVm.state.collectAsStateWithLifecycle()
    val insightRange     by insightVm.range.collectAsStateWithLifecycle()
    val insightAxis      by insightVm.selectedAxis.collectAsStateWithLifecycle()

    // ci-f-001: 홈 진입 시 전날 성과 체크
    LaunchedEffect(screen) {
        if (screen == AppScreen.HOME) prevDayVm.check()
    }

    LaunchedEffect(checkinState) {
        val state = checkinState
        if (state is CheckinUiState.DiaryReady) {
            val entry = runCatching { api.diaryById(state.res.entryId) }.getOrNull()
                ?: runCatching { api.diaryToday() }.getOrNull()
            onActiveDiary(entry)
            onTodayEntry(entry)
            onScreen(AppScreen.DIARY)
        }
    }

    LaunchedEffect(screen) {
        if (screen == AppScreen.FEEDBACK) feedbackVm.load()
    }

    // ci-f-001: 전날 할 일 확인 팝업
    PrevDayCheckDialog(
        state     = prevDayState,
        onDismiss = { prevDayVm.dismiss() },
    )

    when (screen) {
        AppScreen.HOME -> MainRoomHomeScreen(
            todayEntry         = todayEntry,
            nickname           = sessionStore.nickname(),
            onViewProfile      = { onScreen(AppScreen.PROFILE) },
            onViewTutorial     = { onScreen(AppScreen.ONBOARDING) },
            onStartCheckin     = { onScreen(AppScreen.DIARY_WRITE) },
            onViewDiary        = {
                scope.launch {
                    val latestEntry = findLatestDiaryEntry(api)
                    if (latestEntry != null) {
                        onActiveDiary(latestEntry)
                        onScreen(AppScreen.DIARY)
                    }
                }
            },
            onViewCalendar     = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.CHECKIN -> CheckinScreen(
            state           = checkinState,
            filledSlots     = filledSlots,
            sttEnabled      = micPermGranted,
            sttManager      = sttManager,
            ttsManager      = ttsManager,
            onAnswer        = { payload -> checkinVm.submitAnswer(payload) },
            onRetry         = { checkinVm.retry() },
            onBack          = { onScreen(AppScreen.HOME) },
            onGenerateDiary = { checkinVm.generateDiaryNow() },
        )

        AppScreen.DIARY -> {
            val entry = activeDiary ?: todayEntry
            if (entry != null) {
                CustomDiaryScreen(
                    entry          = entry,
                    onBack         = { onScreen(AppScreen.HOME) },
                    onAddSchedule  = { onScreen(AppScreen.CALENDAR) },
                    onEdit         = { req -> diaryVm.editDiary(entry.entryId, req) },
                    onArchive      = { diaryVm.archiveDiary(entry.entryId) { ok ->
                        if (ok) { onTodayEntry(null); onScreen(AppScreen.HOME) }
                    }},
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
                val baseDate = (activeDiary ?: todayEntry)?.createdAt?.take(10)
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
                val entry = activeDiary ?: todayEntry
                if (entry != null) {
                    diaryVm.uploadPhoto(entry.entryId, file)
                }
            },
        )

        AppScreen.FEEDBACK -> FeedbackScreen(
            state        = feedbackState,
            onItemChosen = { itemId -> feedbackVm.onItemChosen(itemId) },
            onRating     = { itemId, rating -> feedbackVm.submitRating(itemId, rating) },
            onComplete   = { itemId, moodAfter -> feedbackVm.onItemCompleted(itemId, moodAfter) },
            onRetry      = { feedbackVm.retry() },
            onBack       = { onScreen(AppScreen.HOME) },
            onSchedule   = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.CALENDAR -> CustomCalendarScreen(
            month          = calMonth,
            entries        = calEntries,
            holidayDates   = calHolidayDates,
            holidayNames   = calHolidayNames,
            dayState       = calDayState,
            onPrev         = { calendarVm.prevMonth() },
            onNext         = { calendarVm.nextMonth() },
            onDay          = { d -> calendarVm.selectDay(d) },
            onViewEntry    = { id ->
                scope.launch {
                    val entry = runCatching { api.diaryById(id) }.getOrNull()
                    onActiveDiary(entry)
                    if (entry != null) onScreen(AppScreen.DIARY)
                }
            },
            onWriteDiary   = { onScreen(AppScreen.DIARY_WRITE) },
            onCreateEvent  = { req -> calendarVm.createEvent(req) },
            onDeleteEvent  = { id -> calendarVm.deleteEvent(id) },
            onBack         = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE -> ProfileScreen(
            profileState     = profileState,
            updating         = updating,
            onUpdateProfile  = { nick, gender, name, job ->
                profileVm.updateProfile(nick, gender, name, job) { _ -> }
            },
            onChangePassword = { cur, new, onDone ->
                profileVm.changePassword(cur, new, onDone)
            },
            onLogout = {
                // us-f-007: 서버 FCM 토큰 무효화 후 로그아웃
                scope.launch {
                    val fcmToken = sessionStore.fcmToken()
                    runCatching {
                        if (!fcmToken.isNullOrBlank()) {
                            api.logout(mapOf("fcmToken" to fcmToken))
                        } else {
                            api.logout()
                        }
                    }
                    sessionStore.clear()
                    RetrofitProvider.invalidate()
                    onScreen(AppScreen.LOGIN)
                }
            },
            onDeleteAccount = { onDone ->
                profileVm.deleteAccount { ok ->
                    if (ok) onScreen(AppScreen.LOGIN)
                    onDone(ok)
                }
            },
            onBack = { onScreen(AppScreen.HOME) },
        )

        // 인사이트 그래프 화면
        AppScreen.INSIGHT_GRAPH -> InsightGraphScreen(
            state         = insightState,
            range         = insightRange,
            selectedAxis  = insightAxis,
            onRangeChange = { r -> insightVm.load(r) },
            onAxisChange  = { axis -> insightVm.setAxis(axis) },
            onBack        = { onScreen(AppScreen.HOME) },
        )

        else -> {}
    }
}

private suspend fun findLatestDiaryEntry(api: ApiService): DiaryEntryRes? {
    val currentMonth = YearMonth.now()
    var recentCalendarItem: com.dailylog.data.remote.dto.CalendarItem? = null

    for (offset in 0..12) {
        val month = currentMonth.minusMonths(offset.toLong())
        val monthItems = runCatching { api.calendarMonth(month.toString()) }.getOrNull().orEmpty()
        val latestInMonth = monthItems.maxByOrNull { it.date }
        if (latestInMonth != null) {
            recentCalendarItem = latestInMonth
            break
        }
    }

    return recentCalendarItem?.entryId?.let { entryId ->
        runCatching { api.diaryById(entryId) }.getOrNull()
    } ?: runCatching { api.diaryToday() }.getOrNull()
}
