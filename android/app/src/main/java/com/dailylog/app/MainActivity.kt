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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.CalendarDayRes
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.CommonCodeRes
import com.dailylog.data.remote.dto.ProfileRes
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
import com.dailylog.ui.screens.DiaryEditScreen
import com.dailylog.ui.screens.DiaryResultScreen
import com.dailylog.ui.screens.DiaryWriteScreen
import com.dailylog.ui.screens.MainRoomHomeScreen
import com.dailylog.ui.screens.MainRoomTutorialScreen
import com.dailylog.ui.screens.RecommendationRatingDialog
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.delay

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
            delay(70)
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
            )
        }

        Text(
            text = "임시 페이지로 돌아가기",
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
    DEV_HUB, SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, ONBOARDING,
    HOME, HOME_TUTORIAL, CHECKIN, DIARY, DIARY_PREVIEW, DIARY_EDIT, DIARY_WRITE, DIARY_RESULT, FEEDBACK, CALENDAR,
    PROFILE, PROFILE_PREVIEW, PROFILE_EDIT, PROFILE_EDIT_PREVIEW, INSIGHT_GRAPH,
}

private data class MockStoreUser(
    val id: String,
    val label: String,
    val profile: ProfileRes,
    val representativeEmotion: String,
    val streakDays: Int,
)

private val mockStoreUsers = listOf(
    MockStoreUser(
        id = "user-a",
        label = "스토어 유저 1",
        profile = ProfileRes(
            userId = "mock-user-a",
            email = "user-a@example.com",
            username = "jiwon_daily",
            nickname = "박지원",
            name = "박지원",
            gender = "여",
            birthDate = "1999-04-12",
            job = "브랜드 디자이너",
            region = "서울",
            createdAt = "2026-03-17T09:00:00",
            purposes = listOf(CommonCodeRes(codeId = "steady", codeName = "꾸준히 기록하기")),
            interests = listOf(
                CommonCodeRes(codeId = "exhibition", codeName = "전시"),
                CommonCodeRes(codeId = "walk", codeName = "산책"),
                CommonCodeRes(codeId = "photo", codeName = "사진"),
            ),
        ),
        representativeEmotion = "joy",
        streakDays = 14,
    ),
)

private fun buildMockProfileDashboard(
    user: MockStoreUser,
    weekStart: LocalDate,
    monthCursor: YearMonth,
    weeklyFilters: List<String>,
    monthlyFilters: List<String>,
): ProfileDashboardData {
    return ProfileDashboardData(
        representativeEmotion = user.representativeEmotion,
        streakDays = user.streakDays,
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

private fun buildMockDiaryEntry(
    date: LocalDate,
    index: Int,
    title: String,
    content: String,
    dominantEmotion: String,
    tags: List<String>,
    highlights: List<String>,
    tomorrowAction: String,
): DiaryEntryRes {
    val metricSeed = 0.48 + (index % 5) * 0.06
    return DiaryEntryRes(
        entryId = "mock-user-a-entry-${date}",
        title = title,
        content = content,
        tags = tags,
        moodVector = mapOf(
            "happy" to (metricSeed + 0.18).coerceAtMost(0.92),
            "ease" to (metricSeed + 0.09).coerceAtMost(0.88),
            "sad" to (0.24 - index * 0.01).coerceAtLeast(0.06),
        ),
        dominantEmotion = dominantEmotion,
        ekmanEmotions = mapOf(
            "happy" to (metricSeed + 0.18).coerceAtMost(0.92),
            "sad" to (0.18 - index * 0.008).coerceAtLeast(0.04),
        ),
        wellnessMetrics = mapOf(
            "stability" to metricSeed.coerceAtMost(0.9),
            "achievement" to (metricSeed + 0.05).coerceAtMost(0.92),
            "energy" to (metricSeed + 0.08).coerceAtMost(0.95),
            "connection" to (metricSeed + 0.03).coerceAtMost(0.9),
            "joy" to (metricSeed + 0.12).coerceAtMost(0.95),
            "ease" to (metricSeed + 0.07).coerceAtMost(0.93),
        ),
        highlights = highlights,
        challenges = listOf("작은 피로감 다독이기"),
        tomorrowAction = mapOf("text" to tomorrowAction),
        createdAt = "${date}T21:00:00",
        updatedAt = "${date}T21:00:00",
    )
}

private fun buildMockUserOneEntries(): List<DiaryEntryRes> {
    val start = LocalDate.of(2026, 3, 5)
    val titles = listOf(
        "전시 포스터 시안 정리",
        "산책하면서 정리한 생각",
        "브랜드 레퍼런스 모으기",
        "작은 성취가 있었던 날",
        "회의 후 마음 다잡기",
        "좋아하는 색을 오래 본 하루",
        "집중이 잘 됐던 오전",
        "커피 한 잔으로 환기한 오후",
        "관찰이 잘된 날의 기록",
        "디자인 피드백을 소화한 날",
        "리듬을 다시 찾은 하루",
        "감정이 차분했던 저녁",
        "작은 산책이 준 안정감",
        "꾸준함이 보인 오늘",
    )
    val emotions = listOf(
        "joy", "ease", "happy", "joy", "ease", "happy", "joy",
        "ease", "happy", "joy", "ease", "happy", "joy", "happy",
    )
    val contents = listOf(
        "전시 포스터 시안을 다듬으면서 화면의 균형을 오래 바라봤다. 작은 정렬 하나가 인상을 크게 바꾼다는 걸 다시 느꼈다.",
        "점심 이후 가볍게 산책을 했더니 답답했던 생각이 많이 풀렸다. 복잡했던 우선순위가 정리되는 느낌이었다.",
        "브랜드 레퍼런스를 모으며 내가 좋아하는 톤이 분명해졌다. 차분하지만 지나치게 무겁지 않은 방향을 계속 붙잡고 싶다.",
        "해야 할 일을 미루지 않고 끝낸 덕분에 마음이 한결 가벼웠다. 오늘은 작지만 분명한 성취가 있었다.",
        "회의에서 받은 피드백을 처음엔 어렵게 느꼈지만, 하나씩 풀어보니 고칠 방향이 선명해졌다.",
        "좋아하는 색 조합을 오래 보다 보니 작업 의욕이 살아났다. 눈이 편안한 화면이 주는 힘이 있다.",
        "오전 시간에 방해 없이 집중해서 중요한 수정 사항을 많이 끝냈다. 몰입이 잘되는 리듬을 다시 확인했다.",
        "커피를 마시며 잠깐 쉬고 나니 다시 화면이 보이기 시작했다. 쉬는 시간을 아끼지 않는 게 더 도움이 됐다.",
        "오늘은 사람들의 반응을 유심히 관찰했다. 왜 어떤 화면은 편안하게 느껴지는지 감각적으로 이해한 하루였다.",
        "피드백을 바로 방어하지 않고 듣는 연습을 했다. 덕분에 다음 수정 방향을 담담하게 잡을 수 있었다.",
        "오전과 오후의 리듬 차이를 인정하니 무리하지 않게 됐다. 내 템포를 지키는 게 오히려 생산적이었다.",
        "저녁엔 억지로 더 하지 않고, 오늘의 감정을 차분히 정리했다. 조용한 시간이 마음을 안정시켰다.",
        "짧은 산책만으로도 몸의 긴장이 꽤 풀렸다. 생각보다 작은 루틴이 오래 가는 힘이 된다.",
        "3월 초부터 매일 기록을 쌓은 덕분에 오늘은 스스로를 조금 믿게 됐다. 꾸준함이 눈에 보이는 날이다.",
    )

    return (0 until 14).map { index ->
        val date = start.plusDays(index.toLong())
        buildMockDiaryEntry(
            date = date,
            index = index,
            title = titles[index],
            content = contents[index],
            dominantEmotion = emotions[index],
            tags = listOf("디자인", "기록", "3월"),
            highlights = listOf("하루 기록", "감정 정리"),
            tomorrowAction = "내일도 10분은 산책하고 하루를 정리하기",
        )
    }
}

private fun DiaryEntryRes.toCalendarItem(): CalendarItem {
    return CalendarItem(
        date = createdAt.take(10),
        entryId = entryId,
        title = title,
        moodVector = moodVector,
        dominantEmotion = dominantEmotion,
        wellnessMetrics = wellnessMetrics,
    )
}

private fun buildMockUserOneEvents(): Map<String, List<CalendarEventRes>> {
    return mapOf(
        "2026-03-18" to listOf(
            CalendarEventRes(
                eventId = "mock-event-0318-1",
                dateLocal = "2026-03-18",
                title = "포트폴리오 시안 점검",
                startTime = "14:00",
                endTime = "15:00",
                source = "manual",
            )
        ),
        "2026-03-12" to listOf(
            CalendarEventRes(
                eventId = "mock-event-0312-1",
                dateLocal = "2026-03-12",
                title = "산책 일정",
                startTime = "18:30",
                endTime = "19:00",
                source = "manual",
            )
        ),
    )
}

private fun buildMockCalendarDay(
    date: String,
    entries: List<DiaryEntryRes>,
    eventsByDate: Map<String, List<CalendarEventRes>>,
): CalendarDayRes {
    return CalendarDayRes(
        date = date,
        diaries = entries.filter { it.createdAt.startsWith(date) },
        events = eventsByDate[date].orEmpty(),
    )
}

private fun mockProfileState(user: MockStoreUser): ProfileUiState {
    return ProfileUiState.Ready(user.profile)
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
private fun ProfilePreviewRoute(
    mockUser: MockStoreUser,
    onScreen: (AppScreen) -> Unit,
) {
    var mockWeekStart by remember { mutableStateOf(LocalDate.of(2026, 3, 16)) }
    var mockMonthCursor by remember { mutableStateOf(YearMonth.of(2026, 3)) }
    var mockWeeklyFilters by remember { mutableStateOf(listOf("happy", "joy", "ease")) }
    var mockMonthlyFilters by remember { mutableStateOf(listOf("happy", "joy", "ease")) }
    val dashboard = remember(mockUser, mockWeekStart, mockMonthCursor, mockWeeklyFilters, mockMonthlyFilters) {
        buildMockProfileDashboard(
            user = mockUser,
            weekStart = mockWeekStart,
            monthCursor = mockMonthCursor,
            weeklyFilters = mockWeeklyFilters,
            monthlyFilters = mockMonthlyFilters,
        )
    }

    CustomProfileScreen(
        profileState = mockProfileState(mockUser),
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
private fun ProfileEditPreviewRoute(
    mockUser: MockStoreUser,
    onScreen: (AppScreen) -> Unit,
) {
    CustomProfileEditScreen(
        profileState = mockProfileState(mockUser),
        updating = false,
        onSaveProfile = { _, _, _ -> },
        onChangePassword = { _, _, onDone -> onDone(true, "목업 모드") },
        onLogout = { done -> done(true) },
        onDeleteAccount = { done -> done(false) },
        onBack = { onScreen(AppScreen.PROFILE_PREVIEW) },
    )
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
    var selectedMockUserId by remember { mutableStateOf(mockStoreUsers.first().id) }
    val selectedMockUser = remember(selectedMockUserId) {
        mockStoreUsers.firstOrNull { it.id == selectedMockUserId } ?: mockStoreUsers.first()
    }

    DisposableEffect(Unit) {
        onDispose {
            dependencies.sttManager.destroy()
            dependencies.ttsManager.destroy()
        }
    }

    if (screen == AppScreen.SPLASH) {
        DailyLogLoadingScreen(onBack = { screen = AppScreen.DEV_HUB })
        return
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

    when (screen) {
        AppScreen.DEV_HUB -> DevHubScreen(
            destinations = listOf(
                DevHubDestination("로그인") { screen = AppScreen.LOGIN },
                DevHubDestination("회원가입") { screen = AppScreen.REGISTER },
                DevHubDestination("비밀번호 찾기") { screen = AppScreen.FORGOT_PASSWORD },
                DevHubDestination("온보딩") { screen = AppScreen.ONBOARDING },
                DevHubDestination("홈") {
                    selectedMockUserId = "user-a"
                    userId = mockStoreUsers.first { it.id == "user-a" }.profile.userId
                    screen = AppScreen.HOME
                },
                DevHubDestination("체크인") { screen = AppScreen.CHECKIN },
                DevHubDestination("일기 보기") { screen = AppScreen.DIARY_PREVIEW },
                DevHubDestination("일기 작성") { screen = AppScreen.DIARY_WRITE },
                DevHubDestination("일기 결과") { screen = AppScreen.DIARY_RESULT },
                DevHubDestination("피드백") { screen = AppScreen.FEEDBACK },
                DevHubDestination("캘린더") { screen = AppScreen.CALENDAR },
                DevHubDestination("로딩 화면") { screen = AppScreen.SPLASH },
                DevHubDestination("프로필") { screen = AppScreen.PROFILE_PREVIEW },
                DevHubDestination("스토어 유저 1") {
                    selectedMockUserId = "user-a"
                    screen = AppScreen.PROFILE_PREVIEW
                },
                DevHubDestination("스토어 유저 2") {
                    selectedMockUserId = "user-b"
                    screen = AppScreen.PROFILE_PREVIEW
                },
                DevHubDestination("스토어 유저 3") {
                    selectedMockUserId = "user-c"
                    screen = AppScreen.PROFILE_PREVIEW
                },
                DevHubDestination("인사이트 그래프") { screen = AppScreen.INSIGHT_GRAPH },
            ),
        )

        AppScreen.LOGIN -> CustomLoginScreen(
            state = authState,
            onLogin = { username, pw -> authVm.login(username, pw) },
            onRegister = { authVm.resetState(); screen = AppScreen.REGISTER },
            onForgotPassword = { authVm.resetState(); screen = AppScreen.FORGOT_PASSWORD },
            onOpenDevHub = { authVm.resetState(); screen = AppScreen.DEV_HUB },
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

        AppScreen.DIARY_PREVIEW -> CustomDiaryScreen(
            entry = sampleDiaryEntry(),
            onBack = { screen = AppScreen.CALENDAR },
            onCreateEvent = {},
            onEdit = {},
            onArchive = {},
        )

        AppScreen.PROFILE_PREVIEW -> ProfilePreviewRoute(
            mockUser = selectedMockUser,
            onScreen = { screen = it },
        )

        AppScreen.PROFILE_EDIT_PREVIEW -> ProfileEditPreviewRoute(
            mockUser = selectedMockUser,
            onScreen = { screen = it },
        )

        AppScreen.SPLASH -> Unit

        else -> MainContent(
            screen = screen,
            onScreen = { screen = it },
            userId = userId.orEmpty(),
            activeMockUser = mockStoreUsers.firstOrNull { it.profile.userId == userId },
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
    activeMockUser: MockStoreUser?,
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
    val mockDiaryUser = activeMockUser?.takeIf { it.id == "user-a" }
    val isMockDiaryMode = mockDiaryUser != null

    var mockEntries by remember(mockDiaryUser?.id) {
        mutableStateOf(if (isMockDiaryMode) buildMockUserOneEntries() else emptyList())
    }
    var mockEventsByDate by remember(mockDiaryUser?.id) {
        mutableStateOf(if (isMockDiaryMode) buildMockUserOneEvents() else emptyMap())
    }
    var mockCurrentEntryId by remember(mockDiaryUser?.id) {
        mutableStateOf(if (isMockDiaryMode) buildMockUserOneEntries().lastOrNull()?.entryId else null)
    }
    var mockCalendarMonth by remember(mockDiaryUser?.id) {
        mutableStateOf(if (isMockDiaryMode) YearMonth.of(2026, 3) else YearMonth.now())
    }
    var mockSelectedDate by remember(mockDiaryUser?.id) {
        mutableStateOf(if (isMockDiaryMode) "2026-03-18" else LocalDate.now().toString())
    }
    var mockWeekStart by remember(mockDiaryUser?.id) { mutableStateOf(LocalDate.of(2026, 3, 16)) }
    var mockMonthCursor by remember(mockDiaryUser?.id) { mutableStateOf(YearMonth.of(2026, 3)) }
    var mockWeeklyFilters by remember(mockDiaryUser?.id) { mutableStateOf(listOf("happy", "joy", "ease")) }
    var mockMonthlyFilters by remember(mockDiaryUser?.id) { mutableStateOf(listOf("happy", "joy", "ease")) }
    var mockRecommendationPending by remember(mockDiaryUser?.id) { mutableStateOf(isMockDiaryMode) }

    val mockEntriesById = remember(mockEntries) { mockEntries.associateBy { it.entryId } }
    val mockCurrentEntry = remember(mockCurrentEntryId, mockEntriesById) {
        mockCurrentEntryId?.let(mockEntriesById::get)
    }
    val mockLatestEntry = remember(mockEntries) { mockEntries.maxByOrNull { it.createdAt } }
    val mockCalendarEntries = remember(mockEntries, mockCalendarMonth) {
        mockEntries
            .filter {
                runCatching { YearMonth.from(LocalDate.parse(it.createdAt.take(10))) }.getOrNull() == mockCalendarMonth
            }
            .map { it.toCalendarItem() }
    }
    val mockCalendarDayState = remember(mockSelectedDate, mockEntries, mockEventsByDate) {
        CalendarDayState.Ready(
            buildMockCalendarDay(
                date = mockSelectedDate,
                entries = mockEntries,
                eventsByDate = mockEventsByDate,
            )
        )
    }
    val mockDashboard = remember(
        mockDiaryUser,
        mockWeekStart,
        mockMonthCursor,
        mockWeeklyFilters,
        mockMonthlyFilters,
    ) {
        mockDiaryUser?.let {
            buildMockProfileDashboard(
                user = it,
                weekStart = mockWeekStart,
                monthCursor = mockMonthCursor,
                weeklyFilters = mockWeeklyFilters,
                monthlyFilters = mockMonthlyFilters,
            )
        } ?: ProfileDashboardData()
    }
    val mockCurrentEntryIndex = remember(mockCurrentEntryId, mockEntries) {
        mockEntries.indexOfFirst { it.entryId == mockCurrentEntryId }
    }
    val mockHasPrevEntry = mockCurrentEntryIndex > 0
    val mockHasNextEntry = mockCurrentEntryIndex >= 0 && mockCurrentEntryIndex < mockEntries.lastIndex
    val feedbackReadyState = feedbackState as? com.dailylog.ui.FeedbackUiState.Ready
    val activeFeedbackRecId = feedbackReadyState?.res?.recId
    val hasPendingRecommendationRating = if (isMockDiaryMode) {
        mockRecommendationPending
    } else {
        activeFeedbackRecId != null &&
            feedbackReadyState.res.recommendations.isNotEmpty() &&
            ratedRecommendationRecId != activeFeedbackRecId
    }

    val openDiaryWriteWithRatingGate = {
        val todayEntry = if (isMockDiaryMode) mockLatestEntry else currentDiaryEntry
        if (todayEntry != null && todayEntry.createdAt.startsWith(LocalDate.now().toString())) {
            homeStatusMessage = "ì˜¤ëŠ˜ì˜ ì¼ê¸°ë¥¼ ì´ë¯¸ ìž‘ì„±í•˜ì˜€ìŠµë‹ˆë‹¤."
        } else if (hasPendingRecommendationRating) {
            pendingDiaryWriteAfterRating = true
            showTempRecommendationRating = true
        } else {
            onScreen(AppScreen.DIARY_WRITE)
        }
    }

    LaunchedEffect(userId) {
        if (userId.isNotBlank() && !isMockDiaryMode) {
            diaryVm.loadTodayEntry()
        }
    }

    LaunchedEffect(checkinState) {
        if (isMockDiaryMode) return@LaunchedEffect
        val state = checkinState
        if (state is CheckinUiState.DiaryReady) {
            diaryVm.resolveEntry(state.res.entryId) { entry ->
                if (entry != null) onScreen(AppScreen.DIARY)
            }
        }
    }

    LaunchedEffect(screen) {
        if ((screen == AppScreen.FEEDBACK || screen == AppScreen.HOME) && !isMockDiaryMode) feedbackVm.load()
    }

    if (showTempRecommendationRating) {
        RecommendationRatingDialog(
            onSubmit = { rating ->
                showTempRecommendationRating = false
                if (isMockDiaryMode) {
                    mockRecommendationPending = false
                } else {
                    val itemId = feedbackReadyState?.res?.recommendations?.firstOrNull()?.itemId.orEmpty()
                    feedbackVm.submitRating(itemId, rating)
                    ratedRecommendationRecId = activeFeedbackRecId
                }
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
            todayEntry = if (isMockDiaryMode) mockLatestEntry else currentDiaryEntry,
            calendarMonth = if (isMockDiaryMode) mockCalendarMonth else calMonth,
            calendarEntries = if (isMockDiaryMode) mockCalendarEntries else calEntries,
            holidayDates = if (isMockDiaryMode) setOf("2026-03-01") else calHolidayDates,
            onViewProfile = { onScreen(AppScreen.PROFILE) },
            onViewTutorial = { onScreen(AppScreen.HOME_TUTORIAL) },
            onOpenTempPage = { onScreen(AppScreen.DEV_HUB) },
            onOpenRecommendationRating = { openDiaryWriteWithRatingGate() /*
                if (isMockDiaryMode && mockRecommendationPending) {
                    showTempRecommendationRating = true
                } else {
                    val todayEntry = if (isMockDiaryMode) mockLatestEntry else currentDiaryEntry
                    if (todayEntry != null && todayEntry.createdAt.startsWith(LocalDate.now().toString())) {
                        homeStatusMessage = "오늘의 일기를 이미 작성하였습니다."
                    } else {
                        onScreen(AppScreen.DIARY_WRITE)
                    }
                }
            */ },
            onStartCheckIn = { openDiaryWriteWithRatingGate() /*
                val todayEntry = if (isMockDiaryMode) mockLatestEntry else currentDiaryEntry
                if (todayEntry != null && todayEntry.createdAt.startsWith(LocalDate.now().toString())) {
                    homeStatusMessage = "오늘의 일기를 이미 작성하였습니다."
                } else {
                    onScreen(AppScreen.DIARY_WRITE)
                }
            */ },
            onViewDiary = {
                if (isMockDiaryMode) {
                    mockLatestEntry?.let { entry ->
                        mockCurrentEntryId = entry.entryId
                        mockSelectedDate = entry.createdAt.take(10)
                        onScreen(AppScreen.DIARY)
                    } ?: run {
                        homeStatusMessage = "일기가 없습니다. 일기를 먼저 작성해주세요."
                    }
                } else {
                    diaryVm.loadLatestEntry { entry ->
                        if (entry != null) {
                            onScreen(AppScreen.DIARY)
                        } else {
                            homeStatusMessage = "일기가 없습니다. 일기를 먼저 작성해주세요."
                        }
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
            val entry = if (isMockDiaryMode) mockCurrentEntry else currentDiaryEntry
            if (entry != null) {
                CustomDiaryScreen(
                    entry = entry,
                    onBack = { onScreen(AppScreen.HOME) },
                    onCreateEvent = { req ->
                        if (isMockDiaryMode) {
                            val nextEvent = CalendarEventRes(
                                eventId = "mock-event-${System.currentTimeMillis()}",
                                dateLocal = req.dateLocal,
                                title = req.title,
                                description = req.description.orEmpty(),
                                startTime = req.startTime.orEmpty(),
                                endTime = req.endTime.orEmpty(),
                                source = "manual",
                            )
                            mockEventsByDate = mockEventsByDate + (
                                req.dateLocal to (mockEventsByDate[req.dateLocal].orEmpty() + nextEvent)
                            )
                            mockSelectedDate = req.dateLocal
                        } else {
                            calendarVm.createEvent(req)
                        }
                    },
                    onEdit = { onScreen(AppScreen.DIARY_EDIT) },
                    onArchive = {
                        if (isMockDiaryMode) {
                            mockEntries = mockEntries.filterNot { it.entryId == entry.entryId }
                            mockCurrentEntryId = mockEntries.lastOrNull { it.entryId != entry.entryId }?.entryId
                            onScreen(AppScreen.HOME)
                        } else {
                            diaryVm.archiveDiary(entry.entryId) { ok ->
                                if (ok) onScreen(AppScreen.HOME)
                            }
                        }
                    },
                    hasPrevEntry = if (isMockDiaryMode) mockHasPrevEntry else false,
                    hasNextEntry = if (isMockDiaryMode) mockHasNextEntry else false,
                    onPrevEntry = if (isMockDiaryMode && mockHasPrevEntry) {
                        {
                            val prevEntry = mockEntries.getOrNull(mockCurrentEntryIndex - 1)
                            if (prevEntry != null) {
                                mockCurrentEntryId = prevEntry.entryId
                                mockSelectedDate = prevEntry.createdAt.take(10)
                            }
                        }
                    } else null,
                    onNextEntry = if (isMockDiaryMode && mockHasNextEntry) {
                        {
                            val nextEntry = mockEntries.getOrNull(mockCurrentEntryIndex + 1)
                            if (nextEntry != null) {
                                mockCurrentEntryId = nextEntry.entryId
                                mockSelectedDate = nextEntry.createdAt.take(10)
                            }
                        }
                    } else null,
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
                    is DiaryWriteUiState.Error    -> "질문을 불러오지 못했어요. 다시 시도해 주세요."
                    else                          -> ""
                },
                isLoadingQuestion = dwState is DiaryWriteUiState.Loading,
                onNextQuestion = { diaryWriteVm.advance() },
                onSkipQuestion = { diaryWriteVm.skip() },
                onBack = { onScreen(AppScreen.HOME) },
                onDone = { onScreen(AppScreen.DIARY_RESULT) },
            )
        }

        AppScreen.DIARY_EDIT -> {
            val entry = if (isMockDiaryMode) mockCurrentEntry else currentDiaryEntry
            if (entry != null) {
                DiaryEditScreen(
                    entry = entry,
                    isSaving = !isMockDiaryMode && diaryEditState is DiaryEditState.Loading,
                    onBack = { onScreen(AppScreen.DIARY) },
                    onAttachPhoto = { file ->
                        if (isMockDiaryMode) {
                            mockEntries = mockEntries.map {
                                if (it.entryId == entry.entryId) {
                                    it.copy(
                                        photos = it.photos + com.dailylog.data.remote.dto.DiaryPhotoRes(
                                            photoId = "mock-photo-${System.currentTimeMillis()}",
                                            url = file.absolutePath,
                                            sortOrder = it.photos.size,
                                            displayOrder = it.photos.size,
                                            createdAt = "${LocalDate.now()}T21:40:00",
                                        )
                                    )
                                } else {
                                    it
                                }
                            }
                        } else {
                            diaryVm.uploadPhoto(entry.entryId, file)
                        }
                    },
                    onSave = { content ->
                        if (isMockDiaryMode) {
                            mockEntries = mockEntries.map {
                                if (it.entryId == entry.entryId) {
                                    it.copy(
                                        content = content,
                                        updatedAt = "${LocalDate.now()}T21:35:00",
                                    )
                                } else {
                                    it
                                }
                            }
                        } else {
                            diaryVm.editDiary(entry.entryId, com.dailylog.data.remote.dto.DiaryEditReq(
                                title = entry.title,
                                body = content,
                            ))
                        }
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
                val entry = currentDiaryEntry
                if (entry != null) {
                    diaryVm.uploadPhoto(entry.entryId, file)
                }
            },
            onEdit = {
                if (isMockDiaryMode) {
                    onScreen(AppScreen.DIARY_EDIT)
                } else {
                    val loadedEntry = currentDiaryEntry
                    if (loadedEntry != null) {
                        onScreen(AppScreen.DIARY_EDIT)
                    } else {
                        diaryVm.loadLatestEntry { entry ->
                            if (entry != null) onScreen(AppScreen.DIARY_EDIT)
                        }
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
            if (isMockDiaryMode) {
                LaunchedEffect(mockSelectedDate) {
                    calendarVm.openDate(mockSelectedDate)
                }
            }

            val calendarScreenEntries = if (isMockDiaryMode) {
                val mockDiaryCalendarEntries = mockEntries
                    .filter {
                        runCatching { YearMonth.from(LocalDate.parse(it.createdAt.take(10))) }.getOrNull() == calMonth
                    }
                    .map { it.toCalendarItem() }
                (calEntries + mockDiaryCalendarEntries).distinctBy { "${it.date}:${it.entryId}" }
            } else {
                calEntries
            }

            val calendarScreenDayState = if (isMockDiaryMode) {
                when (val state = calDayState) {
                    is CalendarDayState.Ready -> {
                        val mockDiariesForDate = mockEntries.filter { it.createdAt.take(10) == state.day.date }
                        CalendarDayState.Ready(state.day.copy(diaries = mockDiariesForDate))
                    }
                    is CalendarDayState.Error -> state
                    CalendarDayState.Loading -> CalendarDayState.Loading
                    CalendarDayState.Idle -> CalendarDayState.Idle
                }
            } else {
                calDayState
            }

            CustomCalendarScreen(
            month = calMonth,
            entries = calendarScreenEntries,
            holidayDates = calHolidayDates,
            holidayNames = if (isMockDiaryMode) mapOf("2026-03-01" to "삼일절") else calHolidayNames,
            dayState = calendarScreenDayState,
            onPrev = {
                if (isMockDiaryMode) {
                    mockCalendarMonth = mockCalendarMonth.minusMonths(1)
                }
                calendarVm.prevMonth()
            },
            onNext = {
                if (isMockDiaryMode) {
                    mockCalendarMonth = mockCalendarMonth.plusMonths(1)
                }
                calendarVm.nextMonth()
            },
            onDay = { d ->
                if (isMockDiaryMode) {
                    mockSelectedDate = d
                }
                calendarVm.selectDay(d)
            },
            onViewEntry = { id ->
                if (isMockDiaryMode) {
                    mockEntriesById[id]?.let { entry ->
                        mockCurrentEntryId = entry.entryId
                        mockSelectedDate = entry.createdAt.take(10)
                        onScreen(AppScreen.DIARY)
                    }
                } else {
                    diaryVm.loadEntryById(id) { entry ->
                        if (entry != null) onScreen(AppScreen.DIARY)
                    }
                }
            },
            onWriteDiary = { onScreen(AppScreen.DIARY_WRITE) },
            onCreateEvent = { req ->
                if (isMockDiaryMode) {
                    mockSelectedDate = req.dateLocal
                }
                calendarVm.createEvent(req)
            },
            onDeleteEvent = { id ->
                if (isMockDiaryMode) {
                    mockEventsByDate = mockEventsByDate.mapValues { (_, events) ->
                        events.filterNot { it.eventId == id }
                    }
                } else {
                    calendarVm.deleteEvent(id)
                }
            },
            onUpdateEvent = { id, req ->
                if (isMockDiaryMode) {
                    mockSelectedDate = req.dateLocal
                    mockEventsByDate = mockEventsByDate.mapValues { (_, events) ->
                        events.map { event ->
                            if (event.eventId == id) {
                                event.copy(
                                    dateLocal = req.dateLocal,
                                    title = req.title,
                                    description = req.description.orEmpty(),
                                    startTime = req.startTime.orEmpty(),
                                    endTime = req.endTime.orEmpty(),
                                )
                            } else {
                                event
                            }
                        }
                    }
                } else {
                    calendarVm.updateEvent(id, req)
                }
            },
            onBack = { onScreen(AppScreen.HOME) },
        )
        }

        AppScreen.PROFILE -> CustomProfileScreen(
            profileState = if (isMockDiaryMode) mockProfileState(mockDiaryUser!!) else profileState,
            dashboard = if (isMockDiaryMode) mockDashboard else profileDashboard,
            updating = if (isMockDiaryMode) false else updating,
            onOpenEdit = { onScreen(AppScreen.PROFILE_EDIT) },
            onToggleWeeklyFilter = { key ->
                if (isMockDiaryMode) {
                    mockWeeklyFilters = toggleMockFilter(mockWeeklyFilters, key)
                } else {
                    profileVm.toggleWeeklyFilter(key)
                }
            },
            onToggleMonthlyFilter = { key ->
                if (isMockDiaryMode) {
                    mockMonthlyFilters = toggleMockFilter(mockMonthlyFilters, key)
                } else {
                    profileVm.toggleMonthlyFilter(key)
                }
            },
            onPrevWeek = {
                if (isMockDiaryMode) {
                    mockWeekStart = mockWeekStart.minusWeeks(1)
                } else {
                    profileVm.prevWeek()
                }
            },
            onNextWeek = {
                if (isMockDiaryMode) {
                    mockWeekStart = mockWeekStart.plusWeeks(1)
                } else {
                    profileVm.nextWeek()
                }
            },
            onPrevMonth = {
                if (isMockDiaryMode) {
                    mockMonthCursor = mockMonthCursor.minusMonths(1)
                } else {
                    profileVm.prevMonth()
                }
            },
            onNextMonth = {
                if (isMockDiaryMode) {
                    mockMonthCursor = mockMonthCursor.plusMonths(1)
                } else {
                    profileVm.nextMonth()
                }
            },
            onBack = { onScreen(AppScreen.HOME) },
        )

        AppScreen.PROFILE_EDIT -> CustomProfileEditScreen(
            profileState = if (isMockDiaryMode) mockProfileState(mockDiaryUser!!) else profileState,
            updating = if (isMockDiaryMode) false else updating,
            onSaveProfile = { nickname, job, region ->
                if (isMockDiaryMode) {
                    onScreen(AppScreen.PROFILE)
                } else {
                    profileVm.updateProfile(nickname, null, null, job, region) { _ -> }
                }
            },
            onChangePassword = { cur, new, onDone ->
                if (isMockDiaryMode) {
                    onDone(true, "목업 유저는 비밀번호를 변경하지 않습니다.")
                } else {
                    profileVm.changePassword(cur, new, onDone)
                }
            },
            onLogout = { onDone ->
                if (isMockDiaryMode) {
                    onDone(true)
                    onScreen(AppScreen.LOGIN)
                } else {
                    dependencies.sessionRepository.clearSession()
                    onDone(true)
                    onScreen(AppScreen.LOGIN)
                }
            },
            onDeleteAccount = { onDone ->
                if (isMockDiaryMode) {
                    onDone(true)
                    onScreen(AppScreen.LOGIN)
                } else {
                    profileVm.deleteAccount { ok ->
                        onDone(ok)
                        if (ok) {
                            onScreen(AppScreen.LOGIN)
                        }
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
