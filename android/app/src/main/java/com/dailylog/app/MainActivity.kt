package com.dailylog.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.FinishRes
import com.dailylog.R
import com.dailylog.data.repository.AuthRepository
import com.dailylog.data.repository.CalendarRepository
import com.dailylog.data.repository.CheckinRepository
import com.dailylog.data.repository.DiaryRepository
import com.dailylog.data.repository.FeedbackRepository
import com.dailylog.data.repository.InsightRepository
import com.dailylog.data.repository.NotificationSettingsRepository
import com.dailylog.data.repository.ProfileGraphRepository
import com.dailylog.data.repository.ProfileRepository
import com.dailylog.data.repository.SessionRepository
import com.dailylog.ui.AuthUiState
import com.dailylog.ui.AuthViewModel
import com.dailylog.ui.AuthViewModelFactory
import com.dailylog.ui.CalendarDayState
import com.dailylog.ui.CalendarViewModel
import com.dailylog.ui.CalendarViewModelFactory
import com.dailylog.ui.DiaryWriteUiState
import com.dailylog.ui.DiaryWriteViewModel
import com.dailylog.ui.DiaryWriteViewModelFactory
import com.dailylog.ui.CustomForgotPasswordScreen
import com.dailylog.ui.CustomLoginScreen
import com.dailylog.ui.CustomRegisterScreen
import com.dailylog.ui.FeedbackViewModel
import com.dailylog.ui.FeedbackViewModelFactory
import com.dailylog.ui.ProfileUiState
import com.dailylog.ui.ProfileViewModel
import com.dailylog.ui.ProfileViewModelFactory
import com.dailylog.ui.DiaryEditState
import com.dailylog.ui.DiaryViewModel
import com.dailylog.ui.DiaryViewModelFactory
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
import com.dailylog.ui.screens.ProfileInterestCodeMap
import com.dailylog.ui.screens.ProfilePurposeCodeMap
import com.dailylog.ui.screens.RecommendationRatingDialog
import com.dailylog.ui.screens.SignupStep2EmailVerificationScreen
import com.dailylog.ui.screens.displayDateRaw
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.StartupPermissionDialog
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.util.AsrManager
import com.dailylog.util.currentOperationalDateKst
import com.dailylog.util.operationalDiaryDate
import com.dailylog.util.TtsManager
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    companion object {
        private const val PERMISSION_TRACE_TAG = "PermissionTrace"
        private const val APP_PREFS_NAME = "dailylog_app_prefs"
        private const val KEY_INITIAL_LOGIN_PERMISSION_REQUESTED = "initial_login_permission_requested"
        private const val KEY_TUTORIAL_SEEN_PREFIX = "tutorial_seen_"
    }

    private val appPrefs by lazy { getSharedPreferences(APP_PREFS_NAME, MODE_PRIVATE) }
    private var micPermissionGranted by mutableStateOf(false)
    private var notifPermissionGranted by mutableStateOf(false)
    private var calendarPermissionGranted by mutableStateOf(false)
    private var initialLoginPermissionRequested by mutableStateOf(false)
    private val pendingPermissionSteps = ArrayDeque<PermissionStep>()
    private var permissionRequestInFlight = false
    private var requiredPermissionRetryBudget = 0
    private var requestedMicPermission = false
    private var requestedCalendarPermission = false
    private var requestedNotificationPermission = false

    private val requestSinglePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Log.d(
                PERMISSION_TRACE_TAG,
                "single permission result granted=$granted pendingBefore=${pendingPermissionSteps.firstOrNull()}",
            )
            pendingPermissionSteps.removeFirstOrNull()
            permissionRequestInFlight = false
            syncPermissionState()
            retryMissingRequiredPermissionsIfNeeded()
            requestNextPermissionStep()
        }

    private val requestCalendarPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            Log.d(PERMISSION_TRACE_TAG, "calendar permission result=$result")
            pendingPermissionSteps.removeFirstOrNull()
            permissionRequestInFlight = false
            syncPermissionState()
            retryMissingRequiredPermissionsIfNeeded()
            requestNextPermissionStep()
        }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        Log.d(PERMISSION_TRACE_TAG, "onCreate sdk=${Build.VERSION.SDK_INT}")
        initialLoginPermissionRequested =
            appPrefs.getBoolean(KEY_INITIAL_LOGIN_PERMISSION_REQUESTED, false)
        syncPermissionState()
        Log.d(
            PERMISSION_TRACE_TAG,
            "after sync needsStartupPermissions=${needsStartupPermissions()}",
        )

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DailyLogAppScreen(
                        micPermissionGranted = micPermissionGranted,
                        calendarPermissionGranted = calendarPermissionGranted,
                        notificationPermissionGranted = notifPermissionGranted,
                        initialLoginPermissionRequested = initialLoginPermissionRequested,
                        onRequestInitialLoginPermissions = { requestInitialLoginPermissionsSilently() },
                        onRequestMicPermission = {
                            requestMicPermissionIfNeeded()
                        },
                        onRequestCalendarPermissions = {
                            requestCalendarPermissionsIfNeeded()
                        },
                        onRequestNotificationPermission = {
                            requestNotificationPermissionIfNeeded()
                        },
                    )
                }
            }
        }
    }

    private fun hasSeenTutorial(userId: String): Boolean {
        if (userId.isBlank()) return true
        return appPrefs.getBoolean("$KEY_TUTORIAL_SEEN_PREFIX$userId", false)
    }

    private fun markTutorialSeen(userId: String) {
        if (userId.isBlank()) return
        appPrefs.edit().putBoolean("$KEY_TUTORIAL_SEEN_PREFIX$userId", true).apply()
    }

    private fun syncPermissionState() {
        micPermissionGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        calendarPermissionGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
        notifPermissionGranted =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        Log.d(
            PERMISSION_TRACE_TAG,
            "sync mic=$micPermissionGranted cal=$calendarPermissionGranted notif=$notifPermissionGranted inFlight=$permissionRequestInFlight",
        )
    }

    private fun needsStartupPermissions(): Boolean {
        return !micPermissionGranted || !calendarPermissionGranted
    }

    private fun requestStartupPermissions() {
        Log.d(PERMISSION_TRACE_TAG, "requestStartupPermissions() called")
        syncPermissionState()
        permissionRequestInFlight = false
        requiredPermissionRetryBudget = 1
        pendingPermissionSteps.clear()
        if (shouldOpenSettingsForRequiredPermissions()) {
            openAppSettings()
            return
        }
        if (!micPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Mic)
        if (!calendarPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Calendar)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifPermissionGranted) {
            pendingPermissionSteps.addLast(PermissionStep.Notification)
        }
        Log.d(PERMISSION_TRACE_TAG, "pending steps=$pendingPermissionSteps")
        requestNextPermissionStep()
    }

    private fun requestMicPermissionIfNeeded() {
        syncPermissionState()
        Log.d(
            PERMISSION_TRACE_TAG,
            "requestMicPermissionIfNeeded micGranted=$micPermissionGranted inFlight=$permissionRequestInFlight",
        )
        if (micPermissionGranted || permissionRequestInFlight) return
        if (shouldOpenSettingsForMic()) {
            openAppSettings()
            return
        }
        permissionRequestInFlight = true
        requestedMicPermission = true
        Log.d(PERMISSION_TRACE_TAG, "launch RECORD_AUDIO from requestMicPermissionIfNeeded")
        requestSinglePermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun requestCalendarPermissionsIfNeeded() {
        requestCalendarPermissionsIfNeeded(allowSettingsRedirect = true)
    }

    private fun requestCalendarPermissionsIfNeeded(allowSettingsRedirect: Boolean) {
        syncPermissionState()
        Log.d(
            PERMISSION_TRACE_TAG,
            "requestCalendarPermissionsIfNeeded calGranted=$calendarPermissionGranted inFlight=$permissionRequestInFlight",
        )
        if (calendarPermissionGranted || permissionRequestInFlight) return
        if (allowSettingsRedirect && shouldOpenSettingsForCalendar()) {
            openAppSettings()
            return
        }
        permissionRequestInFlight = true
        requestedCalendarPermission = true
        Log.d(PERMISSION_TRACE_TAG, "launch CALENDAR from requestCalendarPermissionsIfNeeded")
        requestCalendarPermissions.launch(
            arrayOf(
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.WRITE_CALENDAR,
            )
        )
    }

    private fun requestInitialLoginPermissionsSilently() {
        if (initialLoginPermissionRequested) return

        initialLoginPermissionRequested = true
        appPrefs.edit().putBoolean(KEY_INITIAL_LOGIN_PERMISSION_REQUESTED, true).apply()
        syncPermissionState()
        permissionRequestInFlight = false
        requiredPermissionRetryBudget = 0
        pendingPermissionSteps.clear()
        if (!micPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Mic)
        if (!calendarPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Calendar)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifPermissionGranted) {
            pendingPermissionSteps.addLast(PermissionStep.Notification)
        }
        Log.d(PERMISSION_TRACE_TAG, "initial silent permission steps=$pendingPermissionSteps")
        requestNextPermissionStep()
    }

    private fun requestNotificationPermissionIfNeeded() {
        syncPermissionState()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            notifPermissionGranted = true
            return
        }
        if (notifPermissionGranted || permissionRequestInFlight) return
        permissionRequestInFlight = true
        requestedNotificationPermission = true
        Log.d(PERMISSION_TRACE_TAG, "launch POST_NOTIFICATIONS from requestNotificationPermissionIfNeeded")
        requestSinglePermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun requestNextPermissionStep() {
        if (permissionRequestInFlight) {
            Log.d(PERMISSION_TRACE_TAG, "requestNextPermissionStep blocked: inFlight=true")
            return
        }
        val nextStep = pendingPermissionSteps.firstOrNull() ?: return
        Log.d(PERMISSION_TRACE_TAG, "requestNextPermissionStep next=$nextStep")
        permissionRequestInFlight = true
        when (nextStep) {
            PermissionStep.Mic -> {
                requestedMicPermission = true
                Log.d(PERMISSION_TRACE_TAG, "launch RECORD_AUDIO")
                requestSinglePermission.launch(Manifest.permission.RECORD_AUDIO)
            }
            PermissionStep.Calendar -> {
                requestedCalendarPermission = true
                Log.d(PERMISSION_TRACE_TAG, "launch CALENDAR")
                requestCalendarPermissions.launch(
                    arrayOf(
                        Manifest.permission.READ_CALENDAR,
                        Manifest.permission.WRITE_CALENDAR,
                    )
                )
            }
            PermissionStep.Notification -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestedNotificationPermission = true
                    Log.d(PERMISSION_TRACE_TAG, "launch POST_NOTIFICATIONS")
                    requestSinglePermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    Log.d(PERMISSION_TRACE_TAG, "skip POST_NOTIFICATIONS on sdk=${Build.VERSION.SDK_INT}")
                    pendingPermissionSteps.removeFirstOrNull()
                    permissionRequestInFlight = false
                    requestNextPermissionStep()
                }
            }
        }
    }

    private fun retryMissingRequiredPermissionsIfNeeded() {
        if (permissionRequestInFlight || pendingPermissionSteps.isNotEmpty()) return
        if (requiredPermissionRetryBudget <= 0) return
        if (micPermissionGranted && calendarPermissionGranted) return

        requiredPermissionRetryBudget -= 1
        if (!micPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Mic)
        if (!calendarPermissionGranted) pendingPermissionSteps.addLast(PermissionStep.Calendar)
        Log.d(PERMISSION_TRACE_TAG, "retry required permission steps=$pendingPermissionSteps")
        requestNextPermissionStep()
    }

    private fun shouldOpenSettingsForMic(): Boolean {
        return requestedMicPermission &&
            !micPermissionGranted &&
            !ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)
    }

    private fun shouldOpenSettingsForCalendar(): Boolean {
        val readRationale = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_CALENDAR)
        val writeRationale = ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_CALENDAR)
        return requestedCalendarPermission &&
            !calendarPermissionGranted &&
            !readRationale &&
            !writeRationale
    }

    private fun shouldOpenSettingsForRequiredPermissions(): Boolean {
        return shouldOpenSettingsForMic() || shouldOpenSettingsForCalendar()
    }

    private fun openAppSettings() {
        startActivity(
            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
        )
    }
}

private enum class PermissionStep {
    Mic,
    Calendar,
    Notification,
}

@Composable
private fun DailyLogLoadingScreen() {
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

    }
}

private enum class AppScreen {
    LOGIN, REGISTER, FORGOT_PASSWORD, DEV_HUB, DEV_HUB_DIARY_LOOKUP,
    HOME, HOME_TUTORIAL, DIARY, DIARY_EDIT, DIARY_WRITE, DIARY_RESULT, CALENDAR,
    PROFILE, PROFILE_EDIT, INSIGHT_GRAPH, SIGNUP_STEP2_EMAIL_PREVIEW, TRANSITION_LOADING,
}

private fun FinishRes.toResultEntry(): DiaryEntryRes {
    val operationalDate = currentOperationalDateKst()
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
        tomorrowAction = diary.tomorrowAction.ifEmpty {
            tomorrowAction?.let {
                buildMap {
                    put("schedule_content", it.scheduleContent)
                    put("has_schedule", it.hasSchedule)
                    it.todoId?.let { id -> put("todo_id", id) }
                }
            } ?: emptyMap()
        },
        isArchived = false,
        photos = emptyList(),
        sessionDate = operationalDate.toString(),
        createdAt = "${operationalDate}T00:00:00",
        updatedAt = "${operationalDate}T00:00:00",
        activity_recommendation = activity_recommendation,
    )
}

private fun DiaryEntryRes.withFallbackResultData(fallback: DiaryEntryRes?): DiaryEntryRes {
    if (fallback == null) return this
    return copy(
        activity_recommendation = activity_recommendation ?: fallback.activity_recommendation,
        selectedAxis = selectedAxis.ifBlank { fallback.selectedAxis },
        tomorrowAction = if (tomorrowAction.isNotEmpty()) tomorrowAction else fallback.tomorrowAction,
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
    val notificationSettingsRepository: NotificationSettingsRepository,
    private val profileRepository: ProfileRepository,
    private val profileGraphRepository: ProfileGraphRepository,
    val ttsManager: TtsManager,
    val asrManager: AsrManager,
) {
    val authFactory: AuthViewModelFactory
        get() = AuthViewModelFactory(authRepository)

    val calendarFactory: CalendarViewModelFactory
        get() = CalendarViewModelFactory(calendarRepository)

    val diaryFactory: DiaryViewModelFactory
        get() = DiaryViewModelFactory(diaryRepository)

    val insightFactory: InsightViewModelFactory
        get() = InsightViewModelFactory(insightRepository)

    val profileFactory: ProfileViewModelFactory
        get() = ProfileViewModelFactory(profileRepository, profileGraphRepository)

    fun diaryWriteFactory(userId: String): DiaryWriteViewModelFactory {
        return DiaryWriteViewModelFactory(checkinRepository, userId)
    }

    fun feedbackFactory(userId: String): FeedbackViewModelFactory {
        return FeedbackViewModelFactory(feedbackRepository, userId)
    }

    suspend fun findLatestDiaryEntry(): DiaryEntryRes? {
        return diaryRepository.findLatestEntry()
    }

    suspend fun findTodayDiaryEntry(): DiaryEntryRes? {
        return runCatching { diaryRepository.getEntryForDate(currentOperationalDateKst().toString()) }.getOrNull()
    }

    suspend fun saveOnboardingSelections(purposes: List<String>, interests: List<String>) {
        authRepository.submitOnboarding(purposes, interests)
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
    val notificationSettingsRepository = remember(context) { NotificationSettingsRepository(context) }
    val profileRepository = remember(api, sessionRepository) { ProfileRepository(api, sessionRepository) }
    val profileGraphRepository = remember(api) { ProfileGraphRepository(api) }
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
        notificationSettingsRepository,
        profileRepository,
        profileGraphRepository,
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
            notificationSettingsRepository = notificationSettingsRepository,
            profileRepository = profileRepository,
            profileGraphRepository = profileGraphRepository,
            ttsManager = ttsManager,
            asrManager = asrManager,
        )
    }
}

@Composable
private fun DailyLogAppScreen(
    micPermissionGranted: Boolean,
    calendarPermissionGranted: Boolean,
    notificationPermissionGranted: Boolean,
    initialLoginPermissionRequested: Boolean,
    onRequestInitialLoginPermissions: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onRequestCalendarPermissions: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
) {
    val dependencies = rememberAppDependencies()
    val context = LocalContext.current
    val appPrefs = remember(context) { context.getSharedPreferences("dailylog_app_prefs", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var loginCalendarPermissionDialogVisible by rememberSaveable { mutableStateOf(false) }
    var diaryWriteMicPermissionDialogVisible by rememberSaveable { mutableStateOf(false) }
    var notificationPermissionDialogVisible by rememberSaveable { mutableStateOf(false) }
    var pendingNotificationPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val initialScreen = remember(dependencies.sessionStore) {
        if (dependencies.sessionStore.token().isNullOrBlank()) AppScreen.LOGIN else AppScreen.HOME
    }
    var screen by remember { mutableStateOf(initialScreen) }
    var pendingTransitionTarget by remember { mutableStateOf<AppScreen?>(null) }
    var userId by remember { mutableStateOf<String?>(null) }
    var pendingOnboardingPurpose by remember { mutableStateOf<String?>(null) }
    var notificationSettingsVersion by remember { mutableIntStateOf(0) }
    val refreshNotificationSettings = { notificationSettingsVersion += 1 }
    val token by dependencies.sessionRepository.tokenFlow().collectAsStateWithLifecycle()
    val resolvedUserId = userId ?: dependencies.sessionStore.userId()
    val notificationSettings by produceState<com.dailylog.data.local.NotificationSettings?>(
        initialValue = null,
        key1 = resolvedUserId,
        key2 = notificationSettingsVersion,
    ) {
        value = resolvedUserId?.let { dependencies.notificationSettingsRepository.getSettings(it) }
    }
    val persistNotificationSettings: suspend (String, Boolean, Int, Int) -> Unit =
        { targetUserId, enabled, hour, minute ->
            dependencies.notificationSettingsRepository.saveSettings(
                userId = targetUserId,
                notificationsEnabled = enabled,
                hour = hour,
                minute = minute,
            )
            refreshNotificationSettings()
            dependencies.notificationSettingsRepository.getSettings(targetUserId)?.let {
                DiaryReminderScheduler.schedule(context.applicationContext, it)
            }
        }
    val hasSeenTutorial: (String) -> Boolean = remember(appPrefs) {
        { targetUserId ->
            if (targetUserId.isBlank()) true
            else appPrefs.getBoolean("tutorial_seen_$targetUserId", false)
        }
    }
    val markTutorialSeen: (String) -> Unit = remember(appPrefs) {
        { targetUserId ->
            if (targetUserId.isNotBlank()) {
                appPrefs.edit().putBoolean("tutorial_seen_$targetUserId", true).apply()
            }
        }
    }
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
    var showStartupLoading by rememberSaveable { mutableStateOf(true) }
    DisposableEffect(Unit) {
        onDispose {
            dependencies.ttsManager.destroy()
            dependencies.asrManager.destroy()
        }
    }

    LaunchedEffect(Unit) {
        delay(1200)
        showStartupLoading = false
    }

    if (showStartupLoading) {
        DailyLogLoadingScreen()
        return
    }

    if (screen == AppScreen.TRANSITION_LOADING) {
        LaunchedEffect(pendingTransitionTarget) {
            delay(180)
            screen = pendingTransitionTarget ?: AppScreen.HOME
            pendingTransitionTarget = null
        }
        DailyLogLoadingScreen()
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

    LaunchedEffect(calendarPermissionGranted) {
        if (calendarPermissionGranted) {
            loginCalendarPermissionDialogVisible = false
        }
    }

    LaunchedEffect(micPermissionGranted) {
        if (micPermissionGranted) {
            diaryWriteMicPermissionDialogVisible = false
        }
    }

    LaunchedEffect(notificationPermissionGranted) {
        if (notificationPermissionGranted) {
            notificationPermissionDialogVisible = false
            pendingNotificationPermissionAction?.invoke()
            pendingNotificationPermissionAction = null
        }
    }

    fun navigateTo(target: AppScreen) {
        val shouldShowTransition = screen == AppScreen.HOME &&
            target !in setOf(
                AppScreen.HOME,
                AppScreen.LOGIN,
                AppScreen.REGISTER,
                AppScreen.FORGOT_PASSWORD,
                AppScreen.TRANSITION_LOADING,
            )
        if (shouldShowTransition) {
            pendingTransitionTarget = target
            screen = AppScreen.TRANSITION_LOADING
        } else {
            pendingTransitionTarget = null
            screen = target
        }
    }

    val authVm: AuthViewModel = viewModel(factory = dependencies.authFactory)
    val authState by authVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState is AuthUiState.Success && screen != AppScreen.REGISTER) {
            val currentUserId = dependencies.sessionStore.userId().orEmpty()
            userId = currentUserId
            authVm.resetState()
            screen = if (hasSeenTutorial(currentUserId)) AppScreen.HOME else AppScreen.HOME_TUTORIAL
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

    val requestPermissionsBeforeLogin = gate@{
        if (!calendarPermissionGranted) {
            loginCalendarPermissionDialogVisible = true
            return@gate
        }
    }

    val openDiaryWriteWithMicGate: (() -> Unit) -> Unit = gate@{ onAllowed ->
        if (!micPermissionGranted) {
            diaryWriteMicPermissionDialogVisible = true
            return@gate
        }
        onAllowed()
    }

    val enableNotificationsWithPermissionGate: (() -> Unit) -> Unit = gate@{ onAllowed ->
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || notificationPermissionGranted) {
            onAllowed()
            return@gate
        }
        pendingNotificationPermissionAction = onAllowed
        notificationPermissionDialogVisible = true
    }

    when (screen) {
        AppScreen.LOGIN -> {
            LaunchedEffect(initialLoginPermissionRequested) {
                if (!initialLoginPermissionRequested) {
                    delay(500)
                    onRequestInitialLoginPermissions()
                }
            }

            CustomLoginScreen(
                state = authState,
                onLogin = { username, pw ->
                    requestPermissionsBeforeLogin()
                    if (calendarPermissionGranted) {
                        authVm.login(username, pw)
                    }
                },
                onRegister = { authVm.resetState(); screen = AppScreen.REGISTER },
                onForgotPassword = { authVm.resetState(); screen = AppScreen.FORGOT_PASSWORD },
            )

            if (loginCalendarPermissionDialogVisible) {
                StartupPermissionDialog(
                    needsMicPermission = false,
                    needsCalendarPermission = true,
                    needsNotificationPermission = false,
                    canDismiss = true,
                    onConfirm = onRequestCalendarPermissions,
                    onDismiss = { loginCalendarPermissionDialogVisible = false },
                )
            }
        }

        AppScreen.REGISTER -> {
            CustomRegisterScreen(
                state = authState,
                onRegister = { req, purpose ->
                    pendingOnboardingPurpose = purpose
                    authVm.register(req)
                },
                onRegisterNotificationSettingsSaved = { userId, enabled, hour, minute ->
                    scope.launch {
                        persistNotificationSettings(userId, enabled, hour, minute)
                    }
                },
                onEnableNotificationsRequest = enableNotificationsWithPermissionGate,
                onRegisterCompleted = { purpose ->
                    pendingOnboardingPurpose = purpose
                    authVm.resetState()
                    screen = AppScreen.LOGIN
                },
                onResetAuthState = authVm::resetState,
                onBack = { authVm.resetState(); screen = AppScreen.LOGIN },
            )
        }

        AppScreen.FORGOT_PASSWORD -> CustomForgotPasswordScreen(
            state = authState,
            onSubmit = { _, onResult -> authVm.forgotPassword(onResult) },
            onBack = { authVm.resetState(); screen = AppScreen.LOGIN },
        )

        AppScreen.DEV_HUB -> DevHubScreen(
            onOpenDiaryLookup = { screen = AppScreen.DEV_HUB_DIARY_LOOKUP },
            destinations = listOf(
                DevHubDestination("홈") { screen = AppScreen.HOME },
                DevHubDestination("튜토리얼") { screen = AppScreen.HOME_TUTORIAL },
                DevHubDestination("일기 작성") {
                    openDiaryWriteWithMicGate {
                        screen = AppScreen.DIARY_WRITE
                    }
                },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("캘린더") { screen = AppScreen.CALENDAR },
                DevHubDestination("프로필") { screen = AppScreen.PROFILE },
                DevHubDestination("로그인") { screen = AppScreen.LOGIN },
                DevHubDestination("회원가입2 인증") { screen = AppScreen.SIGNUP_STEP2_EMAIL_PREVIEW },
            )
        )

        AppScreen.SIGNUP_STEP2_EMAIL_PREVIEW -> {
            BackHandler {
                screen = AppScreen.REGISTER
            }

            SignupStep2EmailVerificationScreen(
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
                onBackToHub = { screen = AppScreen.REGISTER },
                onPrev = { screen = AppScreen.REGISTER },
                onNext = {},
                onStatusDismiss = { previewStatusMessage = "" },
            )
        }

        else -> MainContent(
            screen = screen,
            onScreen = ::navigateTo,
            userId = userId.orEmpty(),
            dependencies = dependencies,
            ttsManager = dependencies.ttsManager,
            micPermGranted = micPermissionGranted,
            calendarPermissionGranted = calendarPermissionGranted,
            onOpenDiaryWriteWithMicGate = openDiaryWriteWithMicGate,
            onEnableNotificationsWithPermissionGate = enableNotificationsWithPermissionGate,
            onRequestCalendarPermissions = onRequestCalendarPermissions,
            onTutorialCompleted = markTutorialSeen,
        )
    }

    if (diaryWriteMicPermissionDialogVisible) {
        StartupPermissionDialog(
            needsMicPermission = true,
            needsCalendarPermission = false,
            needsNotificationPermission = false,
            canDismiss = true,
            onConfirm = onRequestMicPermission,
            onDismiss = { diaryWriteMicPermissionDialogVisible = false },
        )
    }

    if (notificationPermissionDialogVisible) {
        StartupPermissionDialog(
            needsMicPermission = false,
            needsCalendarPermission = false,
            needsNotificationPermission = true,
            canDismiss = true,
            onConfirm = onRequestNotificationPermission,
            onDismiss = {
                notificationPermissionDialogVisible = false
                pendingNotificationPermissionAction = null
            },
        )
    }
}

@Composable
private fun MainContent(
    screen: AppScreen,
    onScreen: (AppScreen) -> Unit,
    userId: String,
    dependencies: AppDependencies,
    ttsManager: TtsManager,
    micPermGranted: Boolean,
    calendarPermissionGranted: Boolean,
    onOpenDiaryWriteWithMicGate: ((() -> Unit) -> Unit),
    onEnableNotificationsWithPermissionGate: ((() -> Unit) -> Unit),
    onRequestCalendarPermissions: () -> Unit,
    onTutorialCompleted: (String) -> Unit,
) {
    val diaryWriteVm: DiaryWriteViewModel = viewModel(factory = dependencies.diaryWriteFactory(userId))
    val feedbackVm: FeedbackViewModel = viewModel(factory = dependencies.feedbackFactory(userId))
    val calendarVm: CalendarViewModel = viewModel(factory = dependencies.calendarFactory)
    val profileVm: ProfileViewModel = viewModel(factory = dependencies.profileFactory)
    val diaryVm: DiaryViewModel = viewModel(factory = dependencies.diaryFactory)
    val insightVm: InsightViewModel = viewModel(factory = dependencies.insightFactory)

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notificationSettingsVersion by remember { mutableIntStateOf(0) }
    val refreshNotificationSettings = { notificationSettingsVersion += 1 }
    val notificationSettings by produceState<com.dailylog.data.local.NotificationSettings?>(
        initialValue = null,
        key1 = userId,
        key2 = notificationSettingsVersion,
    ) {
        value = userId.takeIf { it.isNotBlank() }?.let {
            dependencies.notificationSettingsRepository.getSettings(it)
        }
    }
    val persistNotificationSettings: suspend (String, Boolean, Int, Int) -> Unit =
        { targetUserId, enabled, hour, minute ->
            dependencies.notificationSettingsRepository.saveSettings(
                userId = targetUserId,
                notificationsEnabled = enabled,
                hour = hour,
                minute = minute,
            )
            refreshNotificationSettings()
            dependencies.notificationSettingsRepository.getSettings(targetUserId)?.let {
                DiaryReminderScheduler.schedule(context.applicationContext, it)
            }
        }
    val updating by profileVm.updating.collectAsStateWithLifecycle()
    val diaryEditState by diaryVm.editState.collectAsStateWithLifecycle()
    val currentDiaryEntry by diaryVm.currentEntry.collectAsStateWithLifecycle()
    val diaryPhotos by diaryVm.photos.collectAsStateWithLifecycle()
    val diaryNavigation by diaryVm.navigation.collectAsStateWithLifecycle()
    val insightState by insightVm.state.collectAsStateWithLifecycle()
    val insightRange by insightVm.range.collectAsStateWithLifecycle()
    val insightAxis by insightVm.selectedAxis.collectAsStateWithLifecycle()
    val pendingFeedbackRating by feedbackVm.pendingRating.collectAsStateWithLifecycle()
    val pendingFeedbackRecId by feedbackVm.pendingRecId.collectAsStateWithLifecycle()
    var showTempRecommendationRating by remember { mutableStateOf(false) }
    var pendingDiaryWriteAfterRating by remember { mutableStateOf(false) }
    var homeStatusMessage by remember { mutableStateOf("") }
    var diaryBackTarget by rememberSaveable { mutableStateOf(AppScreen.HOME) }
    var diaryEntryNavigationLoading by rememberSaveable { mutableStateOf(false) }
    val finishResultEntry = remember(diaryWriteState) {
        (diaryWriteState as? DiaryWriteUiState.Done)?.result?.toResultEntry()
    }
    val diaryResultEntry = remember(currentDiaryEntry, finishResultEntry) {
        currentDiaryEntry?.withFallbackResultData(finishResultEntry) ?: finishResultEntry
    }

    LaunchedEffect(profileState) {
        val errorState = profileState as? ProfileUiState.Error ?: return@LaunchedEffect
        val message = errorState.msg
        val shouldForceLogin = screen == AppScreen.PROFILE || screen == AppScreen.PROFILE_EDIT
        val tokenMissing = dependencies.sessionRepository.token().isNullOrBlank()
        if (
            shouldForceLogin &&
            tokenMissing &&
            ("401" in message || "AUTH_UNAUTHORIZED" in message || "unauthorized" in message.lowercase())
        ) {
            dependencies.sessionRepository.clearSession()
            onScreen(AppScreen.LOGIN)
        }
    }
    val feedbackReadyState = feedbackState as? com.dailylog.ui.FeedbackUiState.Ready

    fun shouldPromptPendingRecommendation(latestEntry: DiaryEntryRes?): Boolean {
        if (!pendingFeedbackRating || pendingFeedbackRecId == null) return false
        val latestDiaryDate = latestEntry?.operationalDiaryDate()
        return latestDiaryDate != currentOperationalDateKst().toString()
    }

    val requestDiaryWriteOpen = {
        val todayOperationalDate = currentOperationalDateKst().toString()
        scope.launch {
            val todayEntry = dependencies.findTodayDiaryEntry()
            if (todayEntry?.operationalDiaryDate() == todayOperationalDate) {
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

    val openDiaryWriteWithRatingGate = gate@{
        onOpenDiaryWriteWithMicGate {
            scope.launch {
                val latestEntry = runCatching { dependencies.findLatestDiaryEntry() }.getOrNull()
                if (shouldPromptPendingRecommendation(latestEntry)) {
                    pendingDiaryWriteAfterRating = true
                    showTempRecommendationRating = true
                } else {
                    requestDiaryWriteOpen()
                }
            }
        }
    }

    val openDiaryWriteFromHome = gate@{
        onOpenDiaryWriteWithMicGate {
            scope.launch {
                val latestEntry = runCatching { dependencies.findLatestDiaryEntry() }.getOrNull()
                if (shouldPromptPendingRecommendation(latestEntry)) {
                    pendingDiaryWriteAfterRating = true
                    showTempRecommendationRating = true
                } else {
                    requestDiaryWriteOpen()
                }
            }
        }
    }

    val openDiaryFromHome = {
        diaryVm.loadLatestEntry(
            onDone = { entry ->
            if (entry != null) {
                diaryBackTarget = AppScreen.HOME
                onScreen(AppScreen.DIARY)
            } else {
                homeStatusMessage = "일기가 없습니다. 일기를 먼저 작성해주세요."
            }
            },
            onError = { message ->
                homeStatusMessage = message
                onScreen(AppScreen.HOME)
            },
        )
    }

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            diaryVm.loadTodayEntry()
        }
    }

    LaunchedEffect(diaryWriteState) {
        when (val state = diaryWriteState) {
            is DiaryWriteUiState.Done -> {
                onScreen(AppScreen.DIARY_RESULT)
                diaryVm.loadEntryById(state.result.entryId)
                diaryWriteVm.resetState()
            }
            is DiaryWriteUiState.AlreadyDone -> {
                homeStatusMessage = "오늘은 이미 일기를 작성했습니다."
                onScreen(AppScreen.HOME)
            }
            else -> Unit
        }
    }

    LaunchedEffect(screen, currentDiaryEntry?.entryId) {
        if (screen == AppScreen.DIARY && currentDiaryEntry != null) {
            diaryEntryNavigationLoading = false
        }
    }

    LaunchedEffect(screen) {
        if (screen == AppScreen.HOME) feedbackVm.load()
        if (screen == AppScreen.PROFILE || screen == AppScreen.PROFILE_EDIT) {
            profileVm.load()
        }
    }

    if (showTempRecommendationRating) {
        RecommendationRatingDialog(
            onSubmit = { rating ->
                showTempRecommendationRating = false
                feedbackVm.submitRating(rating)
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

    val activity = context as? ComponentActivity
    DisposableEffect(screen, activity) {
        val window = activity?.window
        if (window != null) {
            val softInputMode =
                WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
            window.setSoftInputMode(softInputMode)
        }
        onDispose {
            activity?.window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN,
            )
        }
    }

    if (homeStatusMessage.isNotBlank()) {
        SignupStatusPopup(
            message = homeStatusMessage,
            width = 280.dp,
            textSize = 20.sp,
        )
    }

    val systemBackTarget = remember(screen) {
        when (screen) {
            AppScreen.HOME,
            AppScreen.LOGIN,
            AppScreen.FORGOT_PASSWORD,
            AppScreen.TRANSITION_LOADING -> null
            AppScreen.REGISTER -> AppScreen.LOGIN
            AppScreen.HOME_TUTORIAL -> AppScreen.HOME
            AppScreen.DEV_HUB -> AppScreen.HOME
            AppScreen.DEV_HUB_DIARY_LOOKUP -> AppScreen.DEV_HUB
            AppScreen.SIGNUP_STEP2_EMAIL_PREVIEW -> AppScreen.REGISTER
            AppScreen.DIARY -> diaryBackTarget
            AppScreen.DIARY_EDIT -> AppScreen.DIARY
            AppScreen.DIARY_WRITE -> AppScreen.HOME
            AppScreen.DIARY_RESULT -> AppScreen.HOME
            AppScreen.CALENDAR -> AppScreen.HOME
            AppScreen.PROFILE -> AppScreen.HOME
            AppScreen.PROFILE_EDIT -> AppScreen.PROFILE
            AppScreen.INSIGHT_GRAPH -> AppScreen.HOME
        }
    }

    BackHandler(enabled = systemBackTarget != null) {
        systemBackTarget?.let { target -> onScreen(target) }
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
            onPrevCalendarMonth = { calendarVm.prevMonth() },
            onNextCalendarMonth = { calendarVm.nextMonth() },
            onViewCalendar = { onScreen(AppScreen.CALENDAR) },
        )

        AppScreen.HOME_TUTORIAL -> MainRoomTutorialScreen(
            onClose = {
                onTutorialCompleted(userId)
                onScreen(AppScreen.HOME)
            },
        )

        AppScreen.DEV_HUB_DIARY_LOOKUP -> DevHubDiaryLookupScreen(
            onBack = { onScreen(AppScreen.DEV_HUB) },
            onOpenDiary = { entryId ->
                diaryVm.loadEntryById(
                    entryId = entryId,
                    onDone = { entry ->
                        if (entry != null) {
                            diaryBackTarget = AppScreen.HOME
                            onScreen(AppScreen.DIARY)
                        }
                    },
                    onError = { message ->
                        homeStatusMessage = message
                    },
                )
            },
        )

        AppScreen.DIARY -> {
            val entry = currentDiaryEntry
            if (entry != null) {
                val entryDate = entry.displayDateRaw().takeIf { it.length == 10 }
                androidx.compose.runtime.LaunchedEffect(entry.entryId, entryDate) {
                    entryDate?.let { calendarVm.openDate(it) }
                }
                val scheduledEvents = ((calDayState as? CalendarDayState.Ready)?.day)
                    ?.takeIf { it.date == entryDate }
                    ?.events
                    .orEmpty()
                CustomDiaryScreen(
                    entry = entry,
                    scheduledEvents = scheduledEvents,
                    isEntryNavigationLoading = diaryEntryNavigationLoading,
                    onBack = { onScreen(diaryBackTarget) },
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
                    hasPrevEntry = !diaryNavigation.prevEntryId.isNullOrBlank(),
                    hasNextEntry = !diaryNavigation.nextEntryId.isNullOrBlank(),
                    onPrevEntry = diaryNavigation.prevEntryId?.let { prevEntryId ->
                        {
                            diaryEntryNavigationLoading = true
                            diaryVm.loadEntryById(
                                entryId = prevEntryId,
                                onDone = {
                                    if (it == null) {
                                        diaryEntryNavigationLoading = false
                                    }
                                },
                                onError = { message ->
                                    diaryEntryNavigationLoading = false
                                    homeStatusMessage = message
                                },
                            )
                        }
                    },
                    onNextEntry = diaryNavigation.nextEntryId?.let { nextEntryId ->
                        {
                            diaryEntryNavigationLoading = true
                            diaryVm.loadEntryById(
                                entryId = nextEntryId,
                                onDone = {
                                    if (it == null) {
                                        diaryEntryNavigationLoading = false
                                    }
                                },
                                onError = { message ->
                                    diaryEntryNavigationLoading = false
                                    homeStatusMessage = message
                                },
                            )
                        }
                    },
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "불러올 일기가 없습니다.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF5E4636),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        AppScreen.DIARY_WRITE -> {
            androidx.compose.runtime.LaunchedEffect(micPermGranted) {
                if (!micPermGranted) {
                    onScreen(AppScreen.HOME)
                }
            }
            val dwState = diaryWriteState
            androidx.compose.runtime.LaunchedEffect(Unit) { diaryWriteVm.start() }
            DiaryWriteScreen(
                currentQuestion = when (dwState) {
                    is DiaryWriteUiState.Question -> dwState.text
                    is DiaryWriteUiState.Error -> "질문을 불러오지 못했어요.\n다시 시도해 주세요."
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
                micEnabled = micPermGranted,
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
                val baseDate = currentDiaryEntry?.sessionDate?.takeIf { it.length == 10 }
                    ?: currentDiaryEntry?.createdAt?.take(10)
                val nextDate = runCatching {
                    LocalDate.parse(baseDate).plusDays(1).toString()
                }.getOrElse {
                    LocalDate.now().plusDays(1).toString()
                }
                calendarVm.openDate(nextDate)
                onScreen(AppScreen.CALENDAR)
            },
            onGraph = { onScreen(AppScreen.INSIGHT_GRAPH) },
            onCreateEvent = { req -> calendarVm.createEvent(req) },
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
                    diaryVm.loadLatestEntry(onDone = { entry ->
                        if (entry != null) onScreen(AppScreen.DIARY_EDIT)
                    })
                }
            },
        )

        AppScreen.CALENDAR -> {
            androidx.compose.runtime.LaunchedEffect(calendarPermissionGranted) {
                if (!calendarPermissionGranted) {
                    homeStatusMessage = "캘린더 권한이 필요합니다."
                    onRequestCalendarPermissions()
                    onScreen(AppScreen.HOME)
                }
            }
            CustomCalendarScreen(
                month = calMonth,
                entries = calEntries,
                holidayDates = calHolidayDates,
                holidayNames = calHolidayNames,
                dayState = calDayState,
                onPrev = { calendarVm.prevMonth() },
                onNext = { calendarVm.nextMonth() },
                onDay = { d -> calendarVm.selectDay(d) },
                  onViewDiary = { selectedDate ->
                      calendarVm.resolveDiaryForDate(
                          date = selectedDate,
                          onDone = { diaryEntry ->
                              val entryId = diaryEntry?.entryId
                              if (!entryId.isNullOrBlank()) {
                                  diaryVm.loadEntryById(
                                      entryId = entryId,
                                      onDone = { entry ->
                                          if (entry != null) {
                                              diaryBackTarget = AppScreen.CALENDAR
                                              onScreen(AppScreen.DIARY)
                                          } else {
                                              homeStatusMessage = "선택한 날짜의 일기를 불러오지 못했습니다."
                                          }
                                      },
                                      onError = { message ->
                                          homeStatusMessage = message
                                      },
                                  )
                              } else {
                                  homeStatusMessage = "선택한 날짜에 일기가 없습니다."
                              }
                          },
                          onError = { message ->
                              homeStatusMessage = message
                          },
                      )
                  },
                onWriteDiary = {
                    val today = currentOperationalDateKst().toString()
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
            onSaveProfile = { nickname, job, region, onDone ->
                val currentGender = (profileState as? ProfileUiState.Ready)?.profile?.gender
                profileVm.updateProfile(nickname, currentGender, job, region, onDone)
            },
            onSavePageTwoSelections = { purpose, interests, onDone ->
                val currentUserId = dependencies.sessionStore.userId()
                if (currentUserId == null) {
                    onDone(false)
                    return@CustomProfileEditScreen
                }
                scope.launch {
                    val success = runCatching {
                        val purposeCode = ProfilePurposeCodeMap[purpose]
                            ?: error("Unknown purpose code: $purpose")
                        val interestCodes = interests.map { interest ->
                            ProfileInterestCodeMap[interest]
                                ?: error("Unknown interest code: $interest")
                        }
                        dependencies.saveOnboardingSelections(
                            purposes = listOf(purposeCode),
                            interests = interestCodes,
                        )
                        profileVm.load()
                    }.isSuccess
                    onDone(success)
                }
            },
            notificationEnabled = notificationSettings?.notificationsEnabled ?: false,
            notificationHour = notificationSettings?.hour ?: 21,
            notificationMinute = notificationSettings?.minute ?: 0,
            onEnableNotificationsRequest = onEnableNotificationsWithPermissionGate,
            onSaveNotificationSettings = { enabled, hour, minute ->
                val currentUserId = dependencies.sessionStore.userId()
                if (currentUserId == null) return@CustomProfileEditScreen
                scope.launch {
                    persistNotificationSettings(currentUserId, enabled, hour, minute)
                }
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

        AppScreen.TRANSITION_LOADING -> Unit
        else -> Unit
    }
}
