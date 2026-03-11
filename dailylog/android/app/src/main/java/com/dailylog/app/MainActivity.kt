package com.dailylog.app

import android.Manifest
import android.content.pm.PackageManager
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
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var micPermissionGranted by mutableStateOf(false)

    private val requestMicPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            micPermissionGranted = granted
            if (!granted) {
                Toast.makeText(this, "마이크 권한이 없으면 음성 입력을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        micPermissionGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!micPermissionGranted) {
            requestMicPermission.launch(Manifest.permission.RECORD_AUDIO)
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
    SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, HOME, CHECKIN, DIARY, FEEDBACK, CALENDAR, PROFILE,
}

@Composable
private fun DailyLogAppScreen(micPermissionGranted: Boolean) {
    val context      = androidx.compose.ui.platform.LocalContext.current
    val scope        = rememberCoroutineScope()
    val sessionStore = remember { SessionStore(context) }
    val api          = remember { RetrofitProvider.get(context) }
    val sttManager   = remember { SttManager(context) }
    val ttsManager   = remember { TtsManager(context) }

    var screen      by remember { mutableStateOf(AppScreen.SPLASH) }
    var userId      by remember { mutableStateOf<String?>(null) }
    var todayEntry  by remember { mutableStateOf<DiaryEntryRes?>(null) }
    var activeDiary by remember { mutableStateOf<DiaryEntryRes?>(null) }

    DisposableEffect(Unit) {
        onDispose { sttManager.destroy(); ttsManager.destroy() }
    }

    // Splash: decide whether to show login or home
    LaunchedEffect(Unit) {
        val token = sessionStore.token()
        val uid   = sessionStore.userId()
        if (!token.isNullOrBlank() && !uid.isNullOrBlank()) {
            userId     = uid
            todayEntry = runCatching { api.diaryToday() }.getOrNull()
            screen     = AppScreen.HOME
        } else {
            screen = AppScreen.LOGIN
        }
    }

    if (screen == AppScreen.SPLASH) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val authVm: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(api, sessionStore, context)
    )
    val authState by authVm.state.collectAsStateWithLifecycle()

    // ── Auth flow ──────────────────────────────────────────────────────────────
    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success) {
            userId     = sessionStore.userId()
            todayEntry = runCatching { RetrofitProvider.get(context).diaryToday() }.getOrNull()
            authVm.resetState()
            screen = AppScreen.HOME
        }
    }

    when (screen) {
        AppScreen.LOGIN -> LoginScreen(
            state           = authState,
            onLogin         = { email, pw -> authVm.login(email, pw) },
            onRegister      = { authVm.resetState(); screen = AppScreen.REGISTER },
            onForgotPassword = { authVm.resetState(); screen = AppScreen.FORGOT_PASSWORD },
        )

        AppScreen.REGISTER -> RegisterScreen(
            state      = authState,
            onRegister = { email, pw, nick, ag, gen -> authVm.register(email, pw, nick, ag, gen) },
            onBack     = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(
            state           = authState,
            onSendCode      = { email, onResult -> authVm.forgotPassword(email, onResult) },
            onResetPassword = { token, pw, onDone -> authVm.resetPassword(token, pw, onDone) },
            onBack          = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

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

    val checkinVm: CheckinViewModel   = viewModel(factory = CheckinViewModelFactory(api, userId, context))
    val feedbackVm: FeedbackViewModel = viewModel(factory = FeedbackViewModelFactory(api, userId, context))
    val calendarVm: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(api))
    val profileVm: ProfileViewModel   = viewModel(factory = ProfileViewModelFactory(api, sessionStore))

    val checkinState  by checkinVm.state.collectAsStateWithLifecycle()
    val filledSlots   by checkinVm.filledSlots.collectAsStateWithLifecycle()
    val feedbackState by feedbackVm.state.collectAsStateWithLifecycle()
    val calMonth      by calendarVm.month.collectAsStateWithLifecycle()
    val calEntries    by calendarVm.entries.collectAsStateWithLifecycle()
    val calSelected   by calendarVm.selected.collectAsStateWithLifecycle()
    val profileState  by profileVm.state.collectAsStateWithLifecycle()
    val updating      by profileVm.updating.collectAsStateWithLifecycle()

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

    when (screen) {
        AppScreen.HOME -> HomeScreen(
            todayEntry     = todayEntry,
            nickname       = sessionStore.nickname(),
            onStartCheckin = { scope.launch { checkinVm.start() }; onScreen(AppScreen.CHECKIN) },
            onViewDiary    = { onActiveDiary(todayEntry); onScreen(AppScreen.DIARY) },
            onViewFeedback = { onScreen(AppScreen.FEEDBACK) },
            onViewCalendar = { onScreen(AppScreen.CALENDAR) },
            onViewProfile  = { onScreen(AppScreen.PROFILE) },
        )

        AppScreen.CHECKIN -> CheckinScreen(
            state       = checkinState,
            filledSlots = filledSlots,
            sttEnabled  = micPermGranted,
            sttManager  = sttManager,
            ttsManager  = ttsManager,
            onAnswer    = { payload -> checkinVm.submitAnswer(payload) },
            onRetry     = { checkinVm.retry() },
            onBack      = { onScreen(AppScreen.HOME) },
        )

        AppScreen.DIARY -> {
            val entry = activeDiary ?: todayEntry
            if (entry != null) {
                DiaryScreen(
                    entry      = entry,
                    ttsManager = ttsManager,
                    onFeedback = { onScreen(AppScreen.FEEDBACK) },
                    onBack     = { onScreen(AppScreen.HOME) },
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        AppScreen.FEEDBACK -> FeedbackScreen(
            state        = feedbackState,
            onItemChosen = { itemId -> feedbackVm.onItemChosen(itemId) },
            onRating     = { itemId, rating -> feedbackVm.submitRating(itemId, rating) },
            onComplete   = { itemId -> feedbackVm.onItemCompleted(itemId, null) },
            onRetry      = { feedbackVm.retry() },
            onBack       = { onScreen(AppScreen.HOME) },
        )

        AppScreen.CALENDAR -> CalendarScreen(
            month   = calMonth,
            entries = calEntries,
            selected = calSelected,
            onPrev  = { calendarVm.prevMonth() },
            onNext  = { calendarVm.nextMonth() },
            onDay   = { d -> calendarVm.selectDay(d) },
            onViewEntry = { id ->
                scope.launch {
                    val entry = runCatching { api.diaryById(id) }.getOrNull()
                    onActiveDiary(entry)
                    if (entry != null) onScreen(AppScreen.DIARY)
                }
            },
            onBack  = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE -> ProfileScreen(
            profileState     = profileState,
            updating         = updating,
            onUpdateProfile  = { nick, ag, gen, loc ->
                profileVm.updateProfile(nick, ag, gen, loc) {}
            },
            onChangePassword = { cur, new, onDone ->
                profileVm.changePassword(cur, new, onDone)
            },
            onLogout = {
                sessionStore.clear()
                RetrofitProvider.invalidate()
                onScreen(AppScreen.LOGIN)
            },
            onBack = { onScreen(AppScreen.HOME) },
        )

        else -> {}
    }
}
