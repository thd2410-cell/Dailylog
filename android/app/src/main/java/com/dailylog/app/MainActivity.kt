package com.dailylog.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.R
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
import com.dailylog.ui.CalendarDayState
import com.dailylog.ui.CalendarViewModel
import com.dailylog.ui.CalendarViewModelFactory
import com.dailylog.ui.CheckinScreen
import com.dailylog.ui.CheckinUiState
import com.dailylog.ui.CheckinViewModel
import com.dailylog.ui.CheckinViewModelFactory
import com.dailylog.ui.DiaryWriteUiState
import com.dailylog.ui.DiaryWriteViewModel
import com.dailylog.ui.DiaryWriteViewModelFactory
import com.dailylog.ui.CustomForgotPasswordScreen
import com.dailylog.ui.CustomLoginScreen
import com.dailylog.ui.CustomRegisterScreen
import com.dailylog.ui.FeedbackViewModel
import com.dailylog.ui.FeedbackViewModelFactory
import com.dailylog.ui.OnboardingScreen
import com.dailylog.ui.OnboardingUiState
import com.dailylog.ui.OnboardingViewModel
import com.dailylog.ui.OnboardingViewModelFactory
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
import com.dailylog.ui.screens.DiaryEditScreen
import com.dailylog.ui.screens.DiaryResultScreen
import com.dailylog.ui.screens.DiaryWriteScreen
import com.dailylog.ui.screens.MainRoomHomeScreen
import com.dailylog.ui.screens.MainRoomTutorialScreen
import com.dailylog.ui.screens.RecommendationRatingDialog
import com.dailylog.ui.screens.SignupStep2EmailVerificationScreen
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.delay
import kotlin.random.Random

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

@Composable
private fun DailyLogLoadingScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val frames = remember {
        (0 until 30).mapNotNull { index ->
            val resId = context.resources.getIdentifier(
                "loading_cat_frame_${index.toString().padStart(3, '0')}",
                "drawable",
                context.packageName,
            )
            resId.takeIf { it != 0 }
        }
    }
    var frameIndex by remember(frames) { mutableStateOf(0) }
    var dotCount by remember { mutableStateOf(0) }

    LaunchedEffect(frames) {
        if (frames.isEmpty()) return@LaunchedEffect
        while (true) {
            frameIndex = (frameIndex + 1) % frames.size
            delay(47)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            dotCount = (dotCount + 1) % 4
            delay(420)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.calendar_wallpaper_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "DailyLog",
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 51.sp,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (frames.isNotEmpty()) {
                Image(
                    painter = painterResource(id = frames[frameIndex]),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(250.dp),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.cat),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(220.dp),
                )
            }

            Text(
                text = "Loading" + ".".repeat(dotCount),
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(y = (-28).dp)
                    .width(160.dp),
            )
        }

        Text(
            text = "홈화면으로 돌아가기",
            color = Color(0xFFA36C3E),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clickable(onClick = onBack)
                .padding(bottom = 34.dp),
        )
    }
}

private enum class AppScreen {
    SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, ONBOARDING, DEV_HUB,
    HOME, HOME_TUTORIAL, CHECKIN, DIARY, DIARY_EDIT, DIARY_WRITE, DIARY_RESULT, FEEDBACK, CALENDAR,
    PROFILE, PROFILE_EDIT, INSIGHT_GRAPH, SIGNUP_STEP2_EMAIL_PREVIEW,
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

    val diaryFactory: DiaryViewModelFactory
        get() = DiaryViewModelFactory(diaryRepository)

    val insightFactory: InsightViewModelFactory
        get() = InsightViewModelFactory(insightRepository)

    val profileFactory: ProfileViewModelFactory
        get() = ProfileViewModelFactory(profileRepository, profileGraphRepository)

    fun checkinFactory(userId: String): CheckinViewModelFactory {
        return CheckinViewModelFactory(checkinRepository, userId)
    }

    fun diaryWriteFactory(userId: String): DiaryWriteViewModelFactory {
        return DiaryWriteViewModelFactory(checkinRepository, userId)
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
private fun DailyLogAppScreen(micPermissionGranted: Boolean) {
    val dependencies = rememberAppDependencies()

    val initialScreen = remember(dependencies.sessionStore) {
        if (dependencies.sessionStore.token().isNullOrBlank()) AppScreen.LOGIN else AppScreen.HOME
    }
    var screen by remember { mutableStateOf(initialScreen) }
    var userId by remember { mutableStateOf<String?>(null) }
    var pendingOnboardingPurpose by remember { mutableStateOf<String?>(null) }
    val token by dependencies.sessionRepository.tokenFlow().collectAsStateWithLifecycle()
    var previewEmail by rememberSaveable { mutableStateOf("") }
    var previewVerificationCode by rememberSaveable { mutableStateOf("") }
    var previewBirthDate by rememberSaveable { mutableStateOf("") }
    var previewGender by rememberSaveable { mutableStateOf("남") }
    var previewJob by rememberSaveable { mutableStateOf("") }
    var previewRegion by rememberSaveable { mutableStateOf("") }
    var previewEmailCode by rememberSaveable { mutableStateOf("") }
    var previewVerificationVisible by rememberSaveable { mutableStateOf(false) }
    var previewEmailVerified by rememberSaveable { mutableStateOf(false) }
    var previewSending by rememberSaveable { mutableStateOf(false) }
    var previewStatusMessage by rememberSaveable { mutableStateOf("") }
    var previewCooldownSeconds by rememberSaveable { mutableIntStateOf(0) }
    var previewLastActionAt by rememberSaveable { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            dependencies.sttManager.destroy()
            dependencies.ttsManager.destroy()
        }
    }

    if (screen == AppScreen.SPLASH) {
        DailyLogLoadingScreen(onBack = { screen = AppScreen.HOME })
        return
    }

    LaunchedEffect(token) {
        if (token.isNullOrBlank()) {
            userId = null
            if (screen !in listOf(AppScreen.LOGIN, AppScreen.REGISTER, AppScreen.FORGOT_PASSWORD)) {
                screen = AppScreen.LOGIN
            }
        }
    }

    val authVm: AuthViewModel = viewModel(factory = dependencies.authFactory)
    val authState by authVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success && screen != AppScreen.REGISTER) {
            userId = dependencies.sessionStore.userId()
            authVm.resetState()
            screen = AppScreen.HOME
        }
    }

    LaunchedEffect(previewCooldownSeconds) {
        if (previewCooldownSeconds <= 0) return@LaunchedEffect
        delay(1000)
        if (previewCooldownSeconds > 0) {
            previewCooldownSeconds -= 1
        }
    }

    LaunchedEffect(previewSending) {
        if (!previewSending) return@LaunchedEffect
        delay(600)
        val code = Random.nextInt(100000, 999999).toString()
        previewEmailCode = code
        previewVerificationCode = ""
        previewVerificationVisible = true
        previewEmailVerified = false
        previewCooldownSeconds = 15
        previewSending = false
        previewStatusMessage = "인증번호가 전송되었습니다. 테스트 코드: $code"
    }

    when (screen) {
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
            onRegisterCompleted = { purpose ->
                pendingOnboardingPurpose = purpose
                authVm.resetState()
                screen = AppScreen.LOGIN
            },
            onResetAuthState = authVm::resetState,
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

        AppScreen.DEV_HUB -> DevHubScreen(
            destinations = listOf(
                DevHubDestination("홈") { screen = AppScreen.HOME },
                DevHubDestination("튜토리얼") { screen = AppScreen.HOME_TUTORIAL },
                DevHubDestination("일기 작성") { screen = AppScreen.DIARY_WRITE },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("캘린더") { screen = AppScreen.CALENDAR },
                DevHubDestination("프로필") { screen = AppScreen.PROFILE },
                DevHubDestination("로딩") { screen = AppScreen.SPLASH },
                DevHubDestination("로그인") { screen = AppScreen.LOGIN },
                DevHubDestination("회원가입2 인증") { screen = AppScreen.SIGNUP_STEP2_EMAIL_PREVIEW },
            )
        )

        AppScreen.SPLASH -> Unit

        AppScreen.SIGNUP_STEP2_EMAIL_PREVIEW -> SignupStep2EmailVerificationScreen(
            emailValue = previewEmail,
            emailVerificationValue = previewVerificationCode,
            birthDateValue = previewBirthDate,
            gender = previewGender,
            jobValue = previewJob,
            regionValue = previewRegion,
            isLoading = false,
            isEmailSending = previewSending,
            isEmailVerified = previewEmailVerified,
            isEmailVerificationVisible = previewVerificationVisible,
            emailCooldownSeconds = previewCooldownSeconds,
            statusMessage = previewStatusMessage,
            onEmailChange = {
                previewEmail = it.trim()
                previewEmailCode = ""
                previewVerificationCode = ""
                previewVerificationVisible = false
                previewEmailVerified = false
                previewCooldownSeconds = 0
                previewStatusMessage = ""
            },
            onEmailVerificationChange = {
                previewVerificationCode = it.filter(Char::isDigit).take(6)
                previewStatusMessage = ""
            },
            onBirthDateChange = { previewBirthDate = it.filter(Char::isDigit).take(8) },
            onGenderChange = { previewGender = it },
            onJobChange = { previewJob = it },
            onRegionChange = { previewRegion = it },
            onSendVerification = {
                val now = System.currentTimeMillis()
                val email = previewEmail.trim()
                when {
                    previewSending -> Unit
                    previewCooldownSeconds > 0 -> Unit
                    now - previewLastActionAt < 800L -> Unit
                    email.isBlank() -> previewStatusMessage = "이메일을 입력해주세요."
                    !Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$").matches(email) -> previewStatusMessage = "이메일 형식이 올바르지 않습니다."
                    email.length > 30 -> previewStatusMessage = "이메일은 30자 이하여야 합니다."
                    else -> {
                        previewLastActionAt = now
                        previewSending = true
                    }
                }
            },
            onConfirmVerification = {
                previewStatusMessage = when {
                    !previewVerificationVisible -> "먼저 인증하기를 눌러주세요."
                    previewVerificationCode.length != 6 -> "인증번호 6자리를 입력해주세요."
                    previewEmailCode.isBlank() -> "인증번호를 다시 전송해주세요."
                    previewVerificationCode != previewEmailCode -> "인증번호가 일치하지 않습니다."
                    else -> {
                        previewEmailVerified = true
                        "이메일 인증이 완료되었습니다."
                    }
                }
            },
            onBackToHub = { screen = AppScreen.DEV_HUB },
            onPrev = {},
            onNext = {},
            onStatusDismiss = { previewStatusMessage = "" },
        )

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
    val diaryWriteVm: DiaryWriteViewModel = viewModel(factory = dependencies.diaryWriteFactory(userId))
    val feedbackVm: FeedbackViewModel = viewModel(factory = dependencies.feedbackFactory(userId))
    val calendarVm: CalendarViewModel = viewModel(factory = dependencies.calendarFactory)
    val profileVm: ProfileViewModel = viewModel(factory = dependencies.profileFactory)
    val diaryVm: DiaryViewModel = viewModel(factory = dependencies.diaryFactory)
    val insightVm: InsightViewModel = viewModel(factory = dependencies.insightFactory)

    val checkinState by checkinVm.state.collectAsStateWithLifecycle()
    val filledSlots by checkinVm.filledSlots.collectAsStateWithLifecycle()
    val diaryWriteState by diaryWriteVm.state.collectAsStateWithLifecycle()
    val feedbackState by feedbackVm.state.collectAsStateWithLifecycle()
    val calMonth by calendarVm.month.collectAsStateWithLifecycle()
    val calEntries by calendarVm.entries.collectAsStateWithLifecycle()
    val calDayState by calendarVm.dayState.collectAsStateWithLifecycle()
    val calHolidayDates by calendarVm.holidayDates.collectAsStateWithLifecycle()
    val calHolidayNames by calendarVm.holidayNames.collectAsStateWithLifecycle()
    val profileState by profileVm.state.collectAsStateWithLifecycle()
    val profileDashboard by profileVm.dashboard.collectAsStateWithLifecycle()
    val updating by profileVm.updating.collectAsStateWithLifecycle()
    val diaryEditState by diaryVm.editState.collectAsStateWithLifecycle()
    val currentDiaryEntry by diaryVm.currentEntry.collectAsStateWithLifecycle()
    val insightState by insightVm.state.collectAsStateWithLifecycle()
    val insightRange by insightVm.range.collectAsStateWithLifecycle()
    val insightAxis by insightVm.selectedAxis.collectAsStateWithLifecycle()
    var showTempRecommendationRating by remember { mutableStateOf(false) }
    var pendingDiaryWriteAfterRating by remember { mutableStateOf(false) }
    var ratedRecommendationRecId by remember { mutableStateOf<Int?>(null) }
    var homeStatusMessage by remember { mutableStateOf("") }

    LaunchedEffect(profileState) {
        val errorState = profileState as? ProfileUiState.Error ?: return@LaunchedEffect
        val message = errorState.msg
        val shouldForceLogin = screen == AppScreen.PROFILE || screen == AppScreen.PROFILE_EDIT
        if (shouldForceLogin && ("401" in message || "AUTH_UNAUTHORIZED" in message || "unauthorized" in message.lowercase())) {
            dependencies.sessionRepository.clearSession()
            onScreen(AppScreen.LOGIN)
        }
    }
    val feedbackReadyState = feedbackState as? com.dailylog.ui.FeedbackUiState.Ready
    val activeFeedbackRecId = feedbackReadyState?.res?.recId
    val hasPendingRecommendationRating = activeFeedbackRecId != null &&
        feedbackReadyState.res.recommendations.isNotEmpty() &&
        ratedRecommendationRecId != activeFeedbackRecId

    val openDiaryWriteWithRatingGate = {
        val todayEntry = currentDiaryEntry
        if (todayEntry != null && todayEntry.createdAt.startsWith(LocalDate.now().toString())) {
            homeStatusMessage = "오늘의 일기를 이미 작성하였습니다."
        } else if (hasPendingRecommendationRating) {
            pendingDiaryWriteAfterRating = true
            showTempRecommendationRating = true
        } else {
            onScreen(AppScreen.DIARY_WRITE)
        }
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
        if (screen == AppScreen.FEEDBACK || screen == AppScreen.HOME) feedbackVm.load()
    }

    if (showTempRecommendationRating) {
        RecommendationRatingDialog(
            onSubmit = { rating ->
                showTempRecommendationRating = false
                val itemId = feedbackReadyState?.res?.recommendations?.firstOrNull()?.itemId.orEmpty()
                feedbackVm.submitRating(itemId, rating)
                ratedRecommendationRecId = activeFeedbackRecId
                if (pendingDiaryWriteAfterRating) {
                    pendingDiaryWriteAfterRating = false
                    onScreen(AppScreen.DIARY_WRITE)
                }
            },
        )
    }

    LaunchedEffect(homeStatusMessage) {
        if (homeStatusMessage.isNotBlank()) {
            delay(2000)
            homeStatusMessage = ""
        }
    }

    if (homeStatusMessage.isNotBlank()) {
        SignupStatusPopup(
            message = homeStatusMessage,
            width = 280.dp,
            textSize = 20.sp,
        )
    }

    when (screen) {
        AppScreen.HOME -> MainRoomHomeScreen(
            todayEntry = currentDiaryEntry,
            calendarMonth = calMonth,
            calendarEntries = calEntries,
            holidayDates = calHolidayDates,
            onViewProfile = { onScreen(AppScreen.PROFILE) },
            onViewTutorial = { onScreen(AppScreen.HOME_TUTORIAL) },
            onOpenTempPage = { onScreen(AppScreen.DEV_HUB) },
            onOpenRecommendationRating = { openDiaryWriteWithRatingGate() },
            onStartCheckIn = { openDiaryWriteWithRatingGate() },
            onViewDiary = {
                diaryVm.loadLatestEntry { entry ->
                    if (entry != null) {
                        onScreen(AppScreen.DIARY)
                    } else {
                        homeStatusMessage = "일기가 없습니다. 일기를 먼저 작성해주세요."
                    }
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
                    onCreateEvent = { req -> calendarVm.createEvent(req) },
                    onEdit = { onScreen(AppScreen.DIARY_EDIT) },
                    onArchive = {
                        diaryVm.archiveDiary(entry.entryId) { ok ->
                            if (ok) onScreen(AppScreen.HOME)
                        }
                    },
                    hasPrevEntry = false,
                    hasNextEntry = false,
                    onPrevEntry = null,
                    onNextEntry = null,
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        AppScreen.DIARY_WRITE -> {
            val dwState = diaryWriteState
            androidx.compose.runtime.LaunchedEffect(Unit) { diaryWriteVm.start() }
            DiaryWriteScreen(
                currentQuestion = when (dwState) {
                    is DiaryWriteUiState.Question -> dwState.text
                    is DiaryWriteUiState.Error -> "질문을 불러오지 못했어요. 다시 시도해 주세요."
                    else -> ""
                },
                isLoadingQuestion = dwState is DiaryWriteUiState.Loading,
                onNextQuestion = { diaryWriteVm.advance() },
                onSkipQuestion = { diaryWriteVm.skip() },
                onBack = { onScreen(AppScreen.HOME) },
                onDone = { onScreen(AppScreen.DIARY_RESULT) },
            )
        }

        AppScreen.DIARY_EDIT -> {
            val entry = currentDiaryEntry
            if (entry != null) {
                DiaryEditScreen(
                    entry = entry,
                    isSaving = diaryEditState is DiaryEditState.Loading,
                    onBack = { onScreen(AppScreen.DIARY) },
                    onAttachPhoto = { file -> diaryVm.uploadPhoto(entry.entryId, file) },
                    onSave = { content ->
                        diaryVm.editDiary(
                            entry.entryId,
                            com.dailylog.data.remote.dto.DiaryEditReq(
                                title = entry.title,
                                body = content,
                            )
                        )
                        onScreen(AppScreen.DIARY)
                    },
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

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
                currentDiaryEntry?.let { entry ->
                    diaryVm.uploadPhoto(entry.entryId, file)
                }
            },
            onEdit = {
                val loadedEntry = currentDiaryEntry
                if (loadedEntry != null) {
                    onScreen(AppScreen.DIARY_EDIT)
                } else {
                    diaryVm.loadLatestEntry { entry ->
                        if (entry != null) onScreen(AppScreen.DIARY_EDIT)
                    }
                }
            },
        )

        AppScreen.FEEDBACK -> FeedbackScreen(
            state = feedbackState,
            onItemChosen = { itemId -> feedbackVm.onItemChosen(itemId) },
            onRating = { itemId, rating ->
                feedbackVm.submitRating(itemId, rating)
                ratedRecommendationRecId = activeFeedbackRecId
            },
            onComplete = { itemId, moodAfter -> feedbackVm.onItemCompleted(itemId, moodAfter) },
            onRetry = { feedbackVm.retry() },
            onBack = { onScreen(AppScreen.HOME) },
            onSchedule = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.CALENDAR -> {
            CustomCalendarScreen(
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
                onUpdateEvent = { id, req -> calendarVm.updateEvent(id, req) },
                onBack = { onScreen(AppScreen.HOME) },
            )
        }

        AppScreen.PROFILE -> CustomProfileScreen(
            profileState = profileState,
            dashboard = profileDashboard,
            updating = updating,
            onOpenEdit = { onScreen(AppScreen.PROFILE_EDIT) },
            onLogout = {
                dependencies.sessionRepository.clearSession()
                onScreen(AppScreen.LOGIN)
            },
            onToggleWeeklyFilter = { key -> profileVm.toggleWeeklyFilter(key) },
            onToggleMonthlyFilter = { key -> profileVm.toggleMonthlyFilter(key) },
            onPrevWeek = { profileVm.prevWeek() },
            onNextWeek = { profileVm.nextWeek() },
            onPrevMonth = { profileVm.prevMonth() },
            onNextMonth = { profileVm.nextMonth() },
            onBack = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE_EDIT -> CustomProfileEditScreen(
            profileState = profileState,
            updating = updating,
            onSaveProfile = { nickname, job, region ->
                profileVm.updateProfile(nickname, null, job, region) { _ -> }
            },
            onChangePassword = { cur, new, onDone ->
                profileVm.changePassword(cur, new, onDone)
            },
            onDeleteAccount = { onDone ->
                profileVm.deleteAccount { ok ->
                    onDone(ok)
                    if (ok) {
                        onScreen(AppScreen.LOGIN)
                    }
                }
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
