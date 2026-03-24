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
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.DiaryPhotoRes
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.FinishRes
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
import com.dailylog.ui.screens.DevHubDiaryLookupScreen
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
import com.dailylog.util.AsrManager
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
                    fontSize = 76.5.sp,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp),
            )

            if (frames.isNotEmpty()) {
                Image(
                    painter = painterResource(id = frames[frameIndex]),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(375.dp),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.cat),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(330.dp),
                )
            }

            Text(
                text = "Loading" + ".".repeat(dotCount),
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(y = (-42).dp)
                    .width(240.dp),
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
    SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, ONBOARDING, DEV_HUB, DEV_HUB_DIARY_LOOKUP,
    HOME, HOME_TUTORIAL, CHECKIN, DIARY, DIARY_EDIT, DIARY_WRITE, DIARY_RESULT, FEEDBACK, CALENDAR,
    PROFILE, PROFILE_EDIT, INSIGHT_GRAPH, SIGNUP_STEP2_EMAIL_PREVIEW, DIARY_MOCK, DIARY_EDIT_MOCK,
}

private fun FinishRes.autoScheduleKey(): String? {
    val tomorrowAction = diary.tomorrowAction
    val hasSchedule = tomorrowAction["hasSchedule"] as? Boolean ?: false
    if (!hasSchedule) return null

    val todoId = tomorrowAction["todoId"]?.toString()?.takeIf { it.isNotBlank() }
    val content = listOf("content", "text", "todo")
        .firstNotNullOfOrNull { key -> tomorrowAction[key]?.toString()?.trim()?.takeIf(String::isNotBlank) }

    return todoId ?: content?.let { "${entryId.trim()}:$it" }
}

private fun FinishRes.toAutoScheduleRequest(): CalendarEventReq? {
    val tomorrowAction = diary.tomorrowAction
    val hasSchedule = tomorrowAction["hasSchedule"] as? Boolean ?: false
    if (!hasSchedule) return null

    val content = listOf("content", "text", "todo")
        .firstNotNullOfOrNull { key -> tomorrowAction[key]?.toString()?.trim()?.takeIf(String::isNotBlank) }
        ?: return null

    val dateLocal = tomorrowAction["dateLocal"]?.toString()?.takeIf { it.isNotBlank() }
        ?: LocalDate.now().plusDays(1).toString()
    val startTime = tomorrowAction["startTime"]?.toString()?.takeIf { it.isNotBlank() }
    val endTime = tomorrowAction["endTime"]?.toString()?.takeIf { it.isNotBlank() }

    return CalendarEventReq(
        dateLocal = dateLocal,
        title = content,
        description = "AI가 체크인 대화에서 추출한 일정",
        startTime = startTime,
        endTime = endTime,
    )
}

private fun FinishRes.toResultEntry(): DiaryEntryRes {
    return DiaryEntryRes(
        entryId = entryId,
        title = diary.title,
        content = diary.content,
        body = diary.content,
        tags = diary.tags,
        moodVector = diary.moodVector,
        dominantEmotion = diary.dominantEmotion,
        ekmanEmotions = diary.ekmanEmotions,
        wellnessMetrics = diary.wellnessMetrics,
        selectedAxis = "",
        highlights = diary.highlights,
        challenges = diary.challenges,
        tomorrowAction = diary.tomorrowAction,
        isArchived = false,
        photos = emptyList(),
        createdAt = "${LocalDate.now()}T00:00:00",
        updatedAt = "${LocalDate.now()}T00:00:00",
    )
}

private fun devHubDiaryMockEntry(): DiaryEntryRes {
    return DiaryEntryRes(
        entryId = "devhub-entry-1",
        title = "반가운 일로 채워진 하루",
        content = "오늘은 반가운 일을 많이 만난 하루였다. 아침부터 마음이 가벼웠고, 작은 일에도 웃음이 났다. 점심 이후에는 생각보다 일이 술술 풀려서 성취감도 컸다.\n\n집에 돌아와서는 천천히 하루를 돌아봤다. 특별한 사건이 있던 건 아니지만, 사소한 순간들이 모여 좋은 하루를 만들었다는 느낌이 남는다. 이런 감정을 오래 기억하고 싶다.\n\n오전에는 창문 사이로 들어오는 햇살이 유난히 따뜻하게 느껴졌다. 평소와 다르지 않은 풍경인데도 오늘은 그 장면이 아주 선명하게 기억에 남았다. 커피를 내리는 동안 천천히 숨을 고르고, 오늘 해야 할 일들을 하나씩 정리해보니 막연했던 마음이 조금씩 단단해졌다.\n\n점심 무렵에는 예상보다 일이 빠르게 정리되었다. 미뤄두었던 작업을 끝내고 나니 작은 성취감이 밀려왔고, 그 덕분에 다음 일정까지도 가볍게 이어갈 수 있었다. 누군가와 나눈 짧은 대화도 좋았다. 대단한 내용은 아니었지만, 서로의 하루를 묻고 답하는 그 짧은 순간이 생각보다 오래 마음에 남았다.\n\n저녁에는 집에 돌아와 의자에 앉아 오늘 하루를 다시 떠올렸다. 분주했던 순간도 있었고 잠깐 멈춰 서 있던 순간도 있었지만, 전체적으로는 부드럽고 따뜻한 흐름 안에 있었던 것 같다. 이런 날은 기록으로 남겨두면 나중에 다시 꺼내봤을 때 큰 위로가 될 것 같다.\n\n지금의 나는 아주 대단한 변화를 바라기보다는, 이렇게 작지만 분명한 기쁨을 차곡차곡 쌓아가고 싶다. 오늘의 좋은 감정이 내일의 나에게도 자연스럽게 이어지길 바란다.",
        body = "오늘은 반가운 일을 많이 만난 하루였다. 아침부터 마음이 가벼웠고, 작은 일에도 웃음이 났다. 점심 이후에는 생각보다 일이 술술 풀려서 성취감도 컸다.\n\n집에 돌아와서는 천천히 하루를 돌아봤다. 특별한 사건이 있던 건 아니지만, 사소한 순간들이 모여 좋은 하루를 만들었다는 느낌이 남는다. 이런 감정을 오래 기억하고 싶다.\n\n오전에는 창문 사이로 들어오는 햇살이 유난히 따뜻하게 느껴졌다. 평소와 다르지 않은 풍경인데도 오늘은 그 장면이 아주 선명하게 기억에 남았다. 커피를 내리는 동안 천천히 숨을 고르고, 오늘 해야 할 일들을 하나씩 정리해보니 막연했던 마음이 조금씩 단단해졌다.\n\n점심 무렵에는 예상보다 일이 빠르게 정리되었다. 미뤄두었던 작업을 끝내고 나니 작은 성취감이 밀려왔고, 그 덕분에 다음 일정까지도 가볍게 이어갈 수 있었다. 누군가와 나눈 짧은 대화도 좋았다. 대단한 내용은 아니었지만, 서로의 하루를 묻고 답하는 그 짧은 순간이 생각보다 오래 마음에 남았다.\n\n저녁에는 집에 돌아와 의자에 앉아 오늘 하루를 다시 떠올렸다. 분주했던 순간도 있었고 잠깐 멈춰 서 있던 순간도 있었지만, 전체적으로는 부드럽고 따뜻한 흐름 안에 있었던 것 같다. 이런 날은 기록으로 남겨두면 나중에 다시 꺼내봤을 때 큰 위로가 될 것 같다.\n\n지금의 나는 아주 대단한 변화를 바라기보다는, 이렇게 작지만 분명한 기쁨을 차곡차곡 쌓아가고 싶다. 오늘의 좋은 감정이 내일의 나에게도 자연스럽게 이어지길 바란다.",
        dominantEmotion = "happy",
        wellnessMetrics = mapOf(
            "stability" to 0.72,
            "achievement" to 0.85,
            "energy" to 0.45,
            "connection" to 0.60,
            "joy" to 0.78,
            "ease" to 0.38,
        ),
        tomorrowAction = mapOf(
            "text" to "오늘은 전반적으로 안정감과 성취감이 높은 흐름이었고, 여유와 활력은 상대적으로 낮게 나타났어요. 하루를 잘 해낸 힘은 충분히 있었지만, 회복을 위한 빈 공간은 조금 부족했던 것으로 보여요.\n\n내일은 해야 할 일을 빠르게 몰아서 하기보다, 오전에 가장 중요한 일 하나만 먼저 끝낸 뒤 짧게 바람을 쐬는 시간을 넣어보는 편이 좋아 보여요.\n\n추천 할 일: 점심 전에 10분만 산책하면서 머리를 환기하기",
            "todo" to "점심 전에 10분만 산책하면서 머리를 환기하기",
        ),
        highlights = listOf("회의 정리", "산책 10분"),
        tags = listOf("산책", "커피"),
        photos = listOf(
            DiaryPhotoRes(photoId = "mock-photo-1", url = "mock://photo/1"),
            DiaryPhotoRes(photoId = "mock-photo-2", url = "mock://photo/2"),
        ),
        createdAt = "2026-03-16T09:00:00",
        updatedAt = "2026-03-16T21:00:00",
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
    val asrManager: AsrManager,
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
    val asrManager = remember { AsrManager(context) }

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
        asrManager,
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
            asrManager = asrManager,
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
            dependencies.asrManager.destroy()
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
            onOpenDiaryLookup = { screen = AppScreen.DEV_HUB_DIARY_LOOKUP },
            destinations = listOf(
                DevHubDestination("홈") { screen = AppScreen.HOME },
                DevHubDestination("튜토리얼") { screen = AppScreen.HOME_TUTORIAL },
                DevHubDestination("일기 작성") { screen = AppScreen.DIARY_WRITE },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("일기 확인 목업") { screen = AppScreen.DIARY_MOCK },
                DevHubDestination("일기 편집 목업") { screen = AppScreen.DIARY_EDIT_MOCK },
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
    val diaryWriteFilledCount by diaryWriteVm.filledCount.collectAsStateWithLifecycle()
    val diaryWriteCanFinish by diaryWriteVm.canFinish.collectAsStateWithLifecycle()
    val diaryWriteIsFinishing by diaryWriteVm.isFinishing.collectAsStateWithLifecycle()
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
    val diaryPhotos by diaryVm.photos.collectAsStateWithLifecycle()
    val insightState by insightVm.state.collectAsStateWithLifecycle()
    val insightRange by insightVm.range.collectAsStateWithLifecycle()
    val insightAxis by insightVm.selectedAxis.collectAsStateWithLifecycle()
    var showTempRecommendationRating by remember { mutableStateOf(false) }
    var pendingDiaryWriteAfterRating by remember { mutableStateOf(false) }
    var ratedRecommendationRecId by remember { mutableStateOf<Int?>(null) }
    var homeStatusMessage by remember { mutableStateOf("") }
    var processedAutoScheduleKey by remember { mutableStateOf<String?>(null) }
    val diaryResultEntry = remember(currentDiaryEntry, checkinState, diaryWriteState) {
        currentDiaryEntry
            ?: (checkinState as? CheckinUiState.DiaryReady)?.res?.toResultEntry()
            ?: (diaryWriteState as? DiaryWriteUiState.Done)?.result?.toResultEntry()
    }

    val registerAutoSchedule: (FinishRes) -> Unit = register@{ finishRes ->
        val scheduleKey = finishRes.autoScheduleKey() ?: return@register
        if (processedAutoScheduleKey == scheduleKey) return@register

        val request = finishRes.toAutoScheduleRequest() ?: return@register
        processedAutoScheduleKey = scheduleKey
        calendarVm.createEvent(request) { success ->
            homeStatusMessage = if (success) {
                "AI 일정이 달력에 등록됐어요."
            } else {
                "AI 일정 추출은 됐지만 달력 등록은 실패했어요."
            }
        }
    }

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

    val openDiaryWriteFromHome = {
        if (hasPendingRecommendationRating) {
            pendingDiaryWriteAfterRating = true
            showTempRecommendationRating = true
        } else {
            diaryVm.loadTodayEntry { todayEntry ->
                if (todayEntry != null && todayEntry.createdAt.startsWith(LocalDate.now().toString())) {
                    homeStatusMessage = "오늘은 이미 일기를 작성했습니다."
                } else {
                    diaryWriteVm.prepareFromHome(
                        onReady = { onScreen(AppScreen.DIARY_WRITE) },
                        onResetRequired = {
                            homeStatusMessage = "이전 대화는 끝났지만 일기가 생성되지 않았습니다. 새 세션으로 다시 시작합니다."
                            onScreen(AppScreen.DIARY_WRITE)
                        },
                        onAlreadyDone = {
                            homeStatusMessage = "오늘은 이미 일기를 작성했습니다."
                            onScreen(AppScreen.HOME)
                        },
                        onError = { message ->
                            homeStatusMessage = message
                        },
                    )
                }
            }
        }
    }

    val openDiaryFromHome = {
        diaryVm.loadLatestEntry { entry ->
            if (entry != null) {
                onScreen(AppScreen.DIARY)
            } else {
                homeStatusMessage = "일기가 없습니다. 일기를 먼저 작성해주세요."
            }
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
            registerAutoSchedule(state.res)
            onScreen(AppScreen.DIARY_RESULT)
            diaryVm.loadEntryById(state.res.entryId)
        }
    }

    LaunchedEffect(diaryWriteState) {
        when (val state = diaryWriteState) {
            is DiaryWriteUiState.Done -> {
                registerAutoSchedule(state.result)
                onScreen(AppScreen.DIARY_RESULT)
                diaryVm.loadEntryById(state.result.entryId)
            }
            is DiaryWriteUiState.AlreadyDone -> {
                homeStatusMessage = "오늘은 이미 일기를 작성했습니다."
                onScreen(AppScreen.HOME)
            }
            else -> Unit
        }
    }

    LaunchedEffect(screen) {
        if (screen == AppScreen.FEEDBACK || screen == AppScreen.HOME) feedbackVm.load()
        if (screen == AppScreen.PROFILE || screen == AppScreen.PROFILE_EDIT) profileVm.load()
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
                    openDiaryWriteFromHome()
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
            onOpenRecommendationRating = { openDiaryWriteFromHome() },
            onStartCheckIn = { openDiaryWriteFromHome() },
            onViewDiary = { openDiaryFromHome() },
            onViewCalendar = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.HOME_TUTORIAL -> MainRoomTutorialScreen(
            onClose = { onScreen(AppScreen.HOME) },
        )

        AppScreen.DEV_HUB_DIARY_LOOKUP -> DevHubDiaryLookupScreen(
            onBack = { onScreen(AppScreen.DEV_HUB) },
            onOpenDiary = { entryId ->
                diaryVm.loadEntryById(
                    entryId = entryId,
                    onDone = { entry ->
                        if (entry != null) {
                            onScreen(AppScreen.DIARY)
                        }
                    },
                    onError = { message ->
                        homeStatusMessage = message
                    },
                )
            },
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
                            if (ok) {
                                onScreen(AppScreen.HOME)
                            } else {
                                homeStatusMessage = "현재 서버에서는 일기 보관을 지원하지 않습니다."
                            }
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
                progressCount = diaryWriteFilledCount,
                canFinish = diaryWriteCanFinish,
                isFinishing = diaryWriteIsFinishing,
                onAnswer = { text -> diaryWriteVm.advanceWithAnswer(text) },
                onSkipQuestion = { diaryWriteVm.skip() },
                onResetSession = { diaryWriteVm.resetSession() },
                onBack = { onScreen(AppScreen.HOME) },
                onDone = { diaryWriteVm.finish() },
                asrManager = dependencies.asrManager,
                ttsManager = ttsManager,
            )
        }

        AppScreen.DIARY_EDIT -> {
            val entry = currentDiaryEntry
            if (entry != null) {
                androidx.compose.runtime.LaunchedEffect(entry.entryId) {
                    diaryVm.loadPhotos(entry.entryId)
                }
                DiaryEditScreen(
                    entry = entry,
                    photos = if (diaryPhotos.isNotEmpty()) diaryPhotos else entry.photos,
                    isSaving = diaryEditState is DiaryEditState.Loading,
                    onBack = { onScreen(AppScreen.DIARY) },
                    onAttachPhoto = { file -> diaryVm.uploadPhoto(entry.entryId, file) },
                    onMovePhoto = { photoId, direction -> diaryVm.movePhoto(photoId, direction) },
                    onDeletePhoto = { photoId -> diaryVm.deletePhoto(entry.entryId, photoId) },
                    onSave = { content, photoLayouts ->
                        diaryVm.saveDiaryWithPhotos(entry.entryId, entry.title, content, photoLayouts)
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
            entry = diaryResultEntry,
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

        AppScreen.DIARY_MOCK -> {
            val mockEntry = remember { devHubDiaryMockEntry() }
            CustomDiaryScreen(
                entry = mockEntry,
                onBack = { onScreen(AppScreen.DEV_HUB) },
                onCreateEvent = {},
                onEdit = { onScreen(AppScreen.DIARY_EDIT_MOCK) },
                onArchive = {},
                hasPrevEntry = false,
                hasNextEntry = false,
                onPrevEntry = null,
                onNextEntry = null,
            )
        }

        AppScreen.DIARY_EDIT_MOCK -> {
            val mockEntry = remember { devHubDiaryMockEntry() }
            DiaryEditScreen(
                entry = mockEntry,
                photos = mockEntry.photos,
                isSaving = false,
                onBack = { onScreen(AppScreen.DIARY_MOCK) },
                onAttachPhoto = {},
                onMovePhoto = { _, _ -> },
                onDeletePhoto = {},
                onSave = { _, _ -> },
            )
        }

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
                onViewDiary = { openDiaryFromHome() },
                onWriteDiary = {
                    val today = LocalDate.now().toString()
                    val selectedDay = (calDayState as? CalendarDayState.Ready)?.day
                    if (selectedDay?.date == today && selectedDay.diaries.isNotEmpty()) {
                        homeStatusMessage = "오늘은 이미 일기를 작성했습니다."
                    } else {
                        openDiaryWriteFromHome()
                    }
                },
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
