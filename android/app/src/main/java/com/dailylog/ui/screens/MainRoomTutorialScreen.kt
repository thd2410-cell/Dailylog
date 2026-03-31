package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarDayRes
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.CalendarDayState
import com.dailylog.ui.components.AppBodyFamily
import kotlin.math.PI
import kotlin.math.sin
import java.time.YearMonth

private const val tutorialCanvasWidth = 390f
private const val tutorialCanvasHeight = 844f
private const val tutorialBubbleWiggleFrequency = 0.75f
private const val tutorialBubbleWiggleAmount = 0.50f
private const val tutorialBubbleSmoothness = 0.50f
private val tutorialBubbleColor = Color.White
private val tutorialDiaryResultHighlightCorner = 16.dp

private fun isTutorialPage15(step: TutorialStep): Boolean =
    step.scene == TutorialScene.CALENDAR &&
        step.x == 36f &&
        step.y == 154f &&
        step.width == 318f &&
        step.height == 254f

private fun isTutorialPage6(step: TutorialStep): Boolean =
    step.scene == TutorialScene.DIARY_RESULT &&
        step.x == 68f &&
        step.y == 194f &&
        step.width == 232f &&
        step.height == 197.5f

private fun isTutorialPage10(step: TutorialStep): Boolean =
    step.scene == TutorialScene.DIARY_VIEW &&
        step.x == 57f &&
        step.y == 194f &&
        step.width == 274f &&
        step.height == 185f

private fun isTutorialPage14(step: TutorialStep): Boolean =
    step.scene == TutorialScene.CALENDAR &&
        step.x == 82f &&
        step.y == 106f &&
        step.width == 226f &&
        step.height == 36f

private enum class TutorialScene {
    HOME,
    HOME_MENU,
    DIARY_WRITE,
    DIARY_RESULT,
    DIARY_VIEW,
    CALENDAR,
}

private data class TutorialStep(
    val scene: TutorialScene,
    val drawableId: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val bubbleX: Float,
    val bubbleY: Float,
    val bubbleWidth: Float,
    val connectorInsetFraction: Float = 0.18f,
    val description: String,
)

private val TutorialSteps = listOf(
    TutorialStep(
        scene = TutorialScene.HOME,
        drawableId = R.drawable.cat,
        x = 15.6f,
        y = 420f,
        width = 216.70f,
        height = 319.88f,
        bubbleX = 86f,
        bubbleY = 326f,
        bubbleWidth = 222f,
        description = "일기 작성을 도와주는 캐릭터입니다.\n터치로 대화를 시작할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_WRITE,
        drawableId = 0,
        x = 32f,
        y = 382f,
        width = 325f,
        height = 173f,
        bubbleX = 56f,
        bubbleY = 258f,
        bubbleWidth = 250f,
        description = "이 박스에서 오늘의 질문을 확인할 수 있습니다.\n질문을 읽고 답변 흐름을 따라가면 됩니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_WRITE,
        drawableId = 0,
        x = 143f,
        y = 705f,
        width = 104f,
        height = 48.1f,
        bubbleX = 56f,
        bubbleY = 608f,
        bubbleWidth = 250f,
        description = "가운데 버튼은 답변 시작과 종료를 전환합니다.\n음성 답변을 할 때 가장 먼저 보는 버튼입니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_WRITE,
        drawableId = 0,
        x = 47f,
        y = 705f,
        width = 61f,
        height = 48.1f,
        bubbleX = 122f,
        bubbleY = 360f,
        bubbleWidth = 214f,
        description = "스킵 버튼을 누르면 현재 질문을 건너뛰고\n다음 질문으로 넘어갈 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_WRITE,
        drawableId = 0,
        x = 285f,
        y = 705f,
        width = 61f,
        height = 48.1f,
        bubbleX = 82f,
        bubbleY = 620f,
        bubbleWidth = 220f,
        description = "완료 버튼은 답변이 충분히 쌓였을 때 활성화되며\n일기 결과 페이지로 이동합니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_RESULT,
        drawableId = 0,
        x = 68f,
        y = 194f,
        width = 232f,
        height = 197.5f,
        bubbleX = 44f,
        bubbleY = 36f,
        bubbleWidth = 294f,
        description = "이 영역에서 생성된 일기 내용을 읽습니다.\n오늘의 감정과 흐름을 문장으로 정리해 보여줍니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_RESULT,
        drawableId = 0,
        x = 24f,
        y = 730f,
        width = 324f,
        height = 78f,
        bubbleX = 54f,
        bubbleY = 430f,
        bubbleWidth = 258f,
        description = "하단 버튼에서 사진 추가, 그래프 확인, 홈 이동, 캘린더 이동을 할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.HOME,
        drawableId = R.drawable.diary,
        x = 169.4f,
        y = 620f,
        width = 174.8f,
        height = 83.03f,
        bubbleX = 74f,
        bubbleY = 352f,
        bubbleWidth = 236f,
        connectorInsetFraction = 0.5f,
        description = "일기장을 누르면 최근 일기를\n빠르게 확인할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_VIEW,
        drawableId = 0,
        x = 257f,
        y = 37f,
        width = 94f,
        height = 38f,
        bubbleX = 54f,
        bubbleY = 360f,
        bubbleWidth = 258f,
        description = "오른쪽 위 더보기 버튼으로 편집, 보관, 그래프 같은 추가 기능을 열 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_VIEW,
        drawableId = 0,
        x = 57f,
        y = 194f,
        width = 274f,
        height = 185f,
        bubbleX = 34f,
        bubbleY = 36f,
        bubbleWidth = 292f,
        description = "일기 확인 화면에서는 제목, 감정, 본문을 다시 읽고\n이전 일기와 다음 일기도 넘겨볼 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_VIEW,
        drawableId = 0,
        x = 28f,
        y = 651.05f,
        width = 334f,
        height = 74f,
        bubbleX = 40f,
        bubbleY = 560f,
        bubbleWidth = 284f,
        description = "이 카드에서는 AI가 추천한 활동을 바로 확인할 수 있습니다.\n일기 확인 화면에서 추천 내용을 빠르게 다시 보는 영역입니다.",
    ),
    TutorialStep(
        scene = TutorialScene.DIARY_VIEW,
        drawableId = 0,
        x = 110f,
        y = 731f,
        width = 198f,
        height = 72f,
        bubbleX = 40f,
        bubbleY = 430f,
        bubbleWidth = 286f,
        description = "아래 버튼으로 그래프를 보거나 추천 활동을 일정으로 추가할 수 있습니다.\n일기 내용을 바로 다음 행동으로 이어가는 영역입니다.",
    ),
    TutorialStep(
        scene = TutorialScene.HOME,
        drawableId = 0,
        x = 28.28f,
        y = 112f,
        width = 333.45f,
        height = 310.43f,
        bubbleX = 144f,
        bubbleY = 378f,
        bubbleWidth = 166f,
        connectorInsetFraction = 0.08f,
        description = "벽 달력을 누르면 일정과 감정을\n캘린더에서 확인할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.CALENDAR,
        drawableId = 0,
        x = 82f,
        y = 106f,
        width = 226f,
        height = 36f,
        bubbleX = 46f,
        bubbleY = 360f,
        bubbleWidth = 282f,
        description = "상단 월 이동 헤더에서 이전 달과 다음 달을 넘겨보며 기록을 탐색할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.CALENDAR,
        drawableId = 0,
        x = 36f,
        y = 154f,
        width = 318f,
        height = 254f,
        bubbleX = 150f,
        bubbleY = 430f,
        bubbleWidth = 176f,
        connectorInsetFraction = 0.10f,
        description = "달력 칸을 눌러 날짜별 일기와 일정을 확인할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.CALENDAR,
        drawableId = 0,
        x = 16f,
        y = 420f,
        width = 346f,
        height = 368f,
        bubbleX = 52f,
        bubbleY = 310f,
        bubbleWidth = 270f,
        description = "하단 영역에서는 선택한 날짜의 안내, 일정 목록, 일정 추가, 일기 확인/작성 버튼을 사용할 수 있습니다.",
    ),
    TutorialStep(
        scene = TutorialScene.HOME_MENU,
        drawableId = 0,
        x = 182f,
        y = 32f,
        width = 178f,
        height = 446f,
        bubbleX = 10f,
        bubbleY = 132f,
        bubbleWidth = 240f,
        connectorInsetFraction = 0.30f,
        description = "홈 메뉴에서는 프로필, 튜토리얼, 일기작성, 일기장, 캘린더 같은 주요 기능으로 이동합니다.",
    ),
)

private val tutorialCalendarEntries = listOf(
    CalendarItem(date = "2026-03-03", entryId = "device:tutorial-1", title = "산책"),
    CalendarItem(date = "2026-03-08", entryId = "device:tutorial-2", title = "카페"),
    CalendarItem(date = "2026-03-14", entryId = "device:tutorial-3", title = "독서"),
    CalendarItem(date = "2026-03-19", entryId = "device:tutorial-4", title = "일기"),
    CalendarItem(date = "2026-03-24", entryId = "device:tutorial-5", title = "운동"),
)

private val tutorialDiaryEntry = DiaryEntryRes(
    entryId = "tutorial-entry",
    title = "오늘의 기록",
    content = "아침에는 조금 분주했지만 점심쯤부터 흐름이 안정됐고, 해야 할 일을 하나씩 정리하면서 마음도 차분해졌습니다.\n\n퇴근 전에는 잠깐 산책을 하며 머리를 식혔고, 저녁에는 오늘 있었던 일들을 천천히 돌아보며 기록으로 남기고 싶다는 생각이 들었습니다.\n\n튜토리얼에서는 이런 식으로 제목, 감정, 본문, 일정 카드가 어떻게 배치되는지 먼저 익히면 됩니다.",
    dominantEmotion = "happy",
    highlights = listOf("산책하기", "메일 정리", "내일 일정 확인"),
    wellnessMetrics = mapOf(
        "stability" to 0.72,
        "achievement" to 0.65,
        "energy" to 0.58,
        "connection" to 0.51,
        "joy" to 0.76,
        "ease" to 0.61,
    ),
    tomorrowAction = mapOf(
        "has_schedule" to true,
        "schedule_content" to "내일 오전 9시에 오늘 정리한 메일 다시 확인하기",
        "date_local" to "2026-03-23",
        "start_time" to "09:00",
        "end_time" to "09:30",
    ),
    activity_recommendation = com.dailylog.data.remote.dto.RecommendationSummary(
        recId = 21,
        activityId = 5,
        title = "내일 아침 10분 우선순위 정리하기",
        description = "중요한 일을 먼저 정리하면 하루 흐름이 더 안정됩니다.",
        selectedAxis = "AXIS_OCCUPATIONAL",
        reasonText = "오늘 정리한 흐름을 이어서 내일 아침 우선순위를 가볍게 정리해 보세요.",
        todoId = 3,
    ),
    photos = emptyList(),
    createdAt = "2026-03-22T09:00:00",
)

private val tutorialCalendarDayState = CalendarDayState.Ready(
    CalendarDayRes(
        date = "2026-03-22",
        diaries = listOf(tutorialDiaryEntry),
        events = listOf(
            CalendarEventRes(
                eventId = "tutorial-event-1",
                dateLocal = "2026-03-22",
                title = "팀 회고",
                startTime = "17:00",
                endTime = "18:00",
                source = "manual",
            ),
            CalendarEventRes(
                eventId = "tutorial-event-2",
                dateLocal = "2026-03-22",
                title = "산책",
                startTime = "20:00",
                endTime = "20:30",
                source = "manual",
            )
        ),
)
)

@Composable
private fun TutorialWallCalendar(
    x: Dp,
    y: Dp,
    width: Dp,
    zIndex: Float,
) {
    MainWallCalendar(
        month = YearMonth.of(2026, 3),
        entries = tutorialCalendarEntries,
        holidayDates = setOf("2026-03-01"),
        x = x,
        y = y,
        width = width,
        onPrevMonth = {},
        onNextMonth = {},
        onClick = {},
        zIndex = zIndex,
    )
}

@Composable
fun MainRoomTutorialScreen(
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    var stepIndex by rememberSaveable { mutableStateOf(0) }
    val step = TutorialSteps[stepIndex]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / tutorialCanvasWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / tutorialCanvasHeight)).dp

        Box(
            modifier = Modifier.zIndex(0f)
        ) {
            TutorialSceneContent(step = step, sx = ::sx, sy = ::sy)
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(12f),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (stepIndex > 0) stepIndex -= 1
                        },
                    ),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (stepIndex < TutorialSteps.lastIndex) stepIndex += 1
                        },
                    ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(2f)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawRect(Color(0xCC000000))
                    if (isTutorialPage6(step) || isTutorialPage10(step) || isTutorialPage14(step) || isTutorialPage15(step)) {
                        var left = size.width * (step.x / tutorialCanvasWidth)
                        var top = size.height * (step.y / tutorialCanvasHeight)
                        var width = size.width * (step.width / tutorialCanvasWidth)
                        val height = size.height * (step.height / tutorialCanvasHeight)
                        if (isTutorialPage14(step)) {
                            val horizontalInset = size.width * (5f / tutorialCanvasWidth)
                            val verticalOffset = size.height * (7f / tutorialCanvasHeight)
                            left -= horizontalInset
                            top += verticalOffset
                            width += horizontalInset * 2f
                        }
                        val radius = tutorialDiaryResultHighlightCorner.toPx()
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(width, height),
                            cornerRadius = CornerRadius(radius, radius),
                            blendMode = BlendMode.Clear,
                        )
                    }
                },
        )

        TutorialHighlight(
            step = step,
            sx = ::sx,
            sy = ::sy,
        )

        TutorialBubble(
            step = step,
            sx = ::sx,
            sy = ::sy,
        )

        if (stepIndex > 0) {
            TutorialArrowButton(
                modifier = Modifier
                    .zIndex(6f)
                    .align(Alignment.CenterStart)
                    .offset(x = sx(14f)),
                direction = ArrowDirection.Left,
                onClick = { stepIndex -= 1 },
            )
        }

        if (stepIndex < TutorialSteps.lastIndex) {
            TutorialArrowButton(
                modifier = Modifier
                    .zIndex(6f)
                    .align(Alignment.CenterEnd)
                    .offset(x = -sx(14f)),
                direction = ArrowDirection.Right,
                onClick = { stepIndex += 1 },
            )
        }

        Box(
            modifier = Modifier
                .zIndex(6f)
                .align(Alignment.TopCenter)
                .offset(y = sy(36f))
                .background(Color(0xFDFBF7F1), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                text = "${stepIndex + 1}/${TutorialSteps.size}",
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A3418),
            )
        }

        Image(
            painter = painterResource(id = R.drawable.exit_button),
            contentDescription = "도움말 닫기",
            modifier = Modifier
                .zIndex(30f)
                .align(Alignment.TopStart)
                .offset(x = sx(18f), y = sy(36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                )
                .width(sx(62f))
                .height(sy(62f)),
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
private fun TutorialSceneContent(
    step: TutorialStep,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    when (step.scene) {
        TutorialScene.HOME -> MainRoomScene(sx = sx, sy = sy, menuExpanded = false)
        TutorialScene.HOME_MENU -> MainRoomScene(sx = sx, sy = sy, menuExpanded = true)
        TutorialScene.DIARY_WRITE -> DiaryWriteScreen(
            currentQuestion = "오늘 기분은 어땠나요?",
            isLoadingQuestion = false,
            progressCount = 3,
            canFinish = false,
            isFinishing = false,
            onAnswer = {},
            onSkipQuestion = {},
            onResetSession = {},
            onBack = {},
            onDone = {},
        )
        TutorialScene.DIARY_RESULT -> DiaryResultScreen(
            entry = tutorialDiaryEntry,
            onHome = {},
            onCalendar = {},
            onGraph = {},
            onAttachPhoto = {},
            onEdit = {},
            onSave = {},
            onShare = {},
        )
        TutorialScene.DIARY_VIEW -> CustomDiaryScreen(
            entry = tutorialDiaryEntry,
            scheduledEvents = tutorialCalendarDayState.day.events,
            onBack = {},
            onCreateEvent = {},
            onEdit = {},
            onArchive = {},
            hasPrevEntry = true,
            hasNextEntry = true,
            onPrevEntry = {},
            onNextEntry = {},
        )
        TutorialScene.CALENDAR -> CustomCalendarScreen(
            month = YearMonth.of(2026, 3),
            entries = tutorialCalendarEntries,
            holidayDates = setOf("2026-03-01"),
            holidayNames = mapOf("2026-03-01" to "삼일절"),
            dayState = tutorialCalendarDayState,
            onPrev = {},
            onNext = {},
            onDay = {},
            onViewDiary = {},
            onWriteDiary = {},
            onCreateEvent = {},
            onDeleteEvent = {},
            onUpdateEvent = { _, _ -> },
            onBack = {},
        )
    }
}

@Composable
private fun MainRoomScene(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
    menuExpanded: Boolean,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .offset(x = sx(20f), y = sy(36f))
                .zIndex(3f),
        ) {
            Text(
                text = "DailyLog",
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.96.sp,
                ),
            )
            Text(
                text = "2026.03.22",
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 21.12.sp,
                ),
            )
        }

        TutorialWallCalendar(
            x = sx(28.28f),
            y = sy(112f),
            width = sx(333.45f),
            zIndex = 0f,
        )

        TutorialSceneImage(R.drawable.rug, ((sx(390f) - sx(437.95f)) / 2), sy(652f), sx(437.95f), sy(162f))
        TutorialSceneImage(R.drawable.flowerpot, sx(319f), sy(548f), sx(67.5f), sy(99f))
        TutorialSceneImage(R.drawable.cat, sx(15.6f), sy(420f), sx(216.70f), sy(319.88f), zIndex = 0.5f)
        TutorialSceneImage(R.drawable.wood_table, sx(134.4f), sy(620f), sx(233.24f), sy(131.67f), zIndex = 0.8f)
        TutorialSceneImage(R.drawable.diary, sx(169.4f), sy(620f), sx(174.8f), sy(83.03f), zIndex = 1f)
        TutorialSceneImage(
            R.drawable.paw_button,
            sx(305f),
            sy(40f),
            sx(55f),
            sy(55f),
            zIndex = 3f,
        )

        if (menuExpanded) {
            Column(
                modifier = Modifier
                    .offset(x = sx(182f), y = sy(103f))
                    .width(sx(178f))
                    .zIndex(3f),
                verticalArrangement = Arrangement.spacedBy(sy(8f)),
            ) {
                TutorialMenuCard(label = "프로필", sx = sx, sy = sy)
                TutorialMenuCard(label = "튜토리얼", sx = sx, sy = sy)
                TutorialMenuCard(label = "추천 평가", sx = sx, sy = sy)
                TutorialMenuCard(label = "일기 확인", sx = sx, sy = sy)
                TutorialMenuCard(label = "캘린더", sx = sx, sy = sy)
            }
        }
        Image(
            painter = painterResource(id = R.drawable.arrow_up_button),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(258f), y = sy(23f))
                .width(sx(24f))
                .height(sy(24f)),
        )
        Image(
            painter = painterResource(id = R.drawable.arrow_down_button),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(289f), y = sy(23f))
                .width(sx(24f))
                .height(sy(24f)),
        )
    }
}

@Composable
private fun TutorialMenuCard(
    label: String,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    val iconId = when (label) {
        "프로필" -> R.drawable.profile_menu_icon
        "튜토리얼" -> R.drawable.tutorial_menu_icon
        "임시페이지" -> R.drawable.tutorial_menu_icon
        "추천", "추천 평가" -> R.drawable.diary_view_menu_icon
        "일기 확인", "일기장" -> R.drawable.diary_view_menu_icon
        "일기 작성" -> R.drawable.diary_write_menu_icon
        "캘린더" -> R.drawable.calendar_menu_icon
        else -> R.drawable.tutorial_menu_icon
    }

    Box(
        modifier = Modifier
            .width(sx(178f))
            .height(sy(56f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.wood_end),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 28.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = iconId),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(33.6.dp)
                    .height(33.6.dp),
            )
            Text(
                text = label,
                color = Color(0xFF8D5B23),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
                modifier = Modifier.padding(start = 10.dp),
            )
        }
    }
}

@Composable
private fun TutorialSceneImage(
    drawableId: Int,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    zIndex: Float = 0f,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(zIndex)
            .offset(x = x, y = y)
            .width(width)
            .height(height),
    )
}

@Composable
private fun TutorialQuestionHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(32f), y = sy(382f))
            .width(sx(325f))
            .height(sy(173f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.diary_question_box),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = "오늘 기분은 어땠나요?",
            color = Color(0xFF5B4737),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.8f,
            ),
            modifier = Modifier
                .offset(x = sx(16f), y = sy(66f))
                .width(sx(286f)),
        )
    }
}

@Composable
private fun TutorialDiaryWriteCenterButtonHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(143f), y = sy(705f))
            .width(sx(104f))
            .height(sy(48.1f))
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF1D0A9)),
    ) {
        Text(
            text = "답변시작",
            color = Color(0xFF4F3C2C),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelMedium.fontSize * 1.56f,
            ),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun TutorialDiaryWriteSkipButtonHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(47f), y = sy(705f))
            .width(sx(61f))
            .height(sy(48.1f))
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF1D0A9)),
    ) {
        Text(
            text = "스킵 2",
            color = Color(0xFF4F3C2C),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelMedium.fontSize * 1.56f,
            ),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun TutorialDiaryWriteDoneButtonHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(285f), y = sy(705f))
            .width(sx(61f))
            .height(sy(48.1f))
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF1D0A9)),
    ) {
        Text(
            text = "완료",
            color = Color(0xFF4F3C2C),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelMedium.fontSize * 1.56f,
            ),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun TutorialDiaryResultButtonsHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Row(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(24f), y = sy(730f))
            .width(sx(324f))
            .height(sy(78f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("사진", "그래프", "홈", "캘린더").forEach { label ->
            Box(
                modifier = Modifier
                    .width(sx(72f))
                    .height(sy(52f))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF1D0A9)),
            ) {
                Text(
                    text = label,
                    color = Color(0xFF4F3C2C),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun TutorialDiaryResultButtonsHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4.8f)
            .offset(x = sx(24f), y = sy(730f))
            .width(sx(324f))
            .height(sy(78f)),
    ) {
        val buttons = listOf(
            Triple(R.drawable.diary_photo_button, 4f, 72.45f),
            Triple(R.drawable.diary_graph_button, 87f, 70.38f),
            Triple(R.drawable.diary_home_button, 170f, 70.38f),
            Triple(R.drawable.calendar_add_button, 251f, 68.31f),
        )

        buttons.forEach { (drawableId, x, width) ->
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset(x = sx(x), y = sy(2f))
                    .width(sx(width))
                    .height(sy(70.38f)),
            )
        }
    }
}

@Composable
private fun TutorialDiaryResultBodyHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4.5f)
            .offset(x = sx(68f), y = sy(194f))
            .width(sx(232f))
            .height(sy(197.5f))
            .clip(RoundedCornerShape(tutorialDiaryResultHighlightCorner))
            .border(4.dp, Color(0xFFE35D5D), RoundedCornerShape(tutorialDiaryResultHighlightCorner)),
    )
}

@Composable
private fun TutorialDiaryViewMoreButtonHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Image(
        painter = painterResource(id = R.drawable.diary_more_collapsed_button),
        contentDescription = "더보기",
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(257f), y = sy(37f))
            .width(sx(94f))
            .height(sy(38f)),
    )
}

@Composable
private fun TutorialDiaryViewScheduleCardHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(28f), y = sy(651f))
            .width(sx(334f))
            .height(sy(74f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.calendar_schedule_card),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "00:00 산책하기",
                color = Color(0xFF16120F),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                ),
            )
        }
    }
}

@Composable
private fun TutorialDiaryViewBodyHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(5.5f)
            .offset(x = sx(57f), y = sy(194f))
            .width(sx(274f))
            .height(sy(185f))
            .clip(RoundedCornerShape(tutorialDiaryResultHighlightCorner))
            .background(Color.Transparent)
            .border(4.dp, Color(0xFFE35D5D), RoundedCornerShape(tutorialDiaryResultHighlightCorner))
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = tutorialDiaryEntry.title,
                color = Color.Transparent,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                ),
            )
            Text(
                text = "오늘의 기록",
                color = Color.Transparent,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
            )
            Text(
                text = tutorialDiaryEntry.content,
                color = Color.Transparent,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp,
                    fontSize = 13.sp,
                ),
            )
        }
    }
}

@Composable
private fun TutorialDiaryViewBottomButtonsHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Row(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(110f), y = sy(731f))
            .width(sx(198f))
            .height(sy(72f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("그래프", "일정 추가").forEach { label ->
            Box(
                modifier = Modifier
                    .width(sx(92f))
                    .height(sy(52f))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF1D0A9)),
            ) {
                Text(
                    text = label,
                    color = Color(0xFF4F3C2C),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun TutorialCalendarHeaderHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Row(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(82f), y = sy(106f))
            .width(sx(226f))
            .height(sy(36f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("<", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "2026.03",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(">", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TutorialCalendarGridHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(36f), y = sy(154f))
            .width(sx(318f))
            .height(sy(254f))
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF8F0E3)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf(
                "일 월 화 수 목 금 토",
                "02 03 04 05 06 07 08",
                "09 10 11 12 13 14 15",
                "16 17 18 19 20 21 22",
                "23 24 25 26 27 28 29",
            ).forEachIndexed { index, row ->
                Text(
                    text = row,
                    color = if (index == 0) Color(0xFF8B6A45) else Color(0xFF6B4A2B),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TutorialCalendarBottomHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(16f), y = sy(429f))
            .width(sx(346f))
            .height(sy(368f)),
    ) {
        Box(
            modifier = Modifier
                .offset(x = sx(8f), y = sy(12f))
                .width(sx(244f))
                .height(sy(41f))
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF8E6C9)),
        ) {
            Text(
                text = "3월 22일",
                color = Color(0xFF6B4A2B),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Box(
            modifier = Modifier
                .offset(x = sx(266f), y = sy(12f))
                .width(sx(39.4f))
                .height(sy(41f))
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF1D0A9)),
        ) {
            Text("+", color = Color(0xFF4F3C2C), fontSize = 26.sp, modifier = Modifier.align(Alignment.Center))
        }
        Box(
            modifier = Modifier
                .offset(x = sx(4f), y = sy(76f))
                .width(sx(338f))
                .height(sy(70.4f))
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF8E6C9)),
        ) {
            Text(
                text = "17:00 팀 회고",
                color = Color(0xFF6B4A2B),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 18.dp),
            )
        }
        Row(
            modifier = Modifier
                .offset(x = sx(46f), y = sy(310f))
                .width(sx(252f))
                .height(sy(54f)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf("일기 확인", "일기 작성").forEach { label ->
                Box(
                    modifier = Modifier
                        .width(sx(118f))
                        .height(sy(44f))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF1D0A9)),
                ) {
                    Text(
                        text = label,
                        color = Color(0xFF4F3C2C),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AppBodyFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialDiaryViewBottomButtonsHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(110f), y = sy(731f))
            .width(sx(198f))
            .height(sy(72f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.diary_graph_button),
            contentDescription = "그래프 버튼",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .width(sx(72f))
                .height(sy(72f)),
        )
        Image(
            painter = painterResource(id = R.drawable.calendar_add_button),
            contentDescription = "일정 추가 버튼",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(126f))
                .width(sx(72f))
                .height(sy(72f)),
        )
    }
}

@Composable
private fun TutorialCalendarHeaderHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    TutorialMonthHeaderReal(
        month = YearMonth.of(2026, 3),
        x = sx(82f),
        y = sy(120f),
        width = sx(226f),
        arrowWidth = sx(16.83f),
        arrowHeight = sy(19.89f),
        arrowDrawableId = R.drawable.calendar_nav_arrow,
        fontSize = sy(14f).value.sp,
        zIndex = 4f,
    )
}

@Composable
private fun TutorialCalendarGridHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(35.6f), y = sy(153.7f))
            .width(sx(317.9f))
            .height(sy(254.1f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.image_16),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        TutorialCalendarGridReal(
            month = YearMonth.of(2026, 3),
            selectedDate = "2026-03-22",
            today = "2026-03-22",
            entryByDate = tutorialCalendarEntries.groupBy { it.date },
            holidayDates = setOf("2026-03-01"),
            pawStampDrawableId = R.drawable.paw_stamp,
            weekCount = 5,
            boardHeaderRatio = 34f / 423f,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f),
        )
    }
}

@Composable
private fun TutorialCalendarBottomHighlightReal(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(
        modifier = Modifier
            .zIndex(4f)
            .offset(x = sx(16f), y = sy(420f))
            .width(sx(346f))
            .height(sy(388f)),
    ) {
        TutorialCalendarInfoCardReal(
            description = "2026년 3월 22일",
            x = sx(2f),
            y = sy(9f),
            width = 215.9.dp,
            height = sy(41f),
            backgroundDrawableId = R.drawable.signup1_progress_bg,
            zIndex = 4f,
            textAlignStart = true,
            fontScale = 1f,
        )
        Image(
            painter = painterResource(id = R.drawable.calendar_add_button),
            contentDescription = "일정 추가",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(309f), y = sy(9f))
                .width(sx(39.4f))
                .height(sy(41f)),
        )
        Box(
            modifier = Modifier
                .offset(x = sx(4f), y = sy(56f))
                .width(sx(338f))
                .height(sy(70.4f)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_schedule_card),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            Text(
                text = "17:00",
                color = Color(0xFF16120F),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                ),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 22.dp),
            )
            Text(
                text = "팀 회고",
                color = Color(0xFF16120F),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                ),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 110.dp),
            )
        }
        Image(
            painter = painterResource(id = R.drawable.calendar_event_popup_paper),
            contentDescription = "일기 확인 버튼",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(214f), y = sy(300f))
                .width(sx(125f))
                .height(sy(55f)),
        )
        Box(
            modifier = Modifier
                .offset(x = sx(214f), y = sy(300f))
                .width(sx(125f))
                .height(sy(55f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "일기 확인",
                color = Color(0xFF4F3C2C),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun TutorialMonthHeaderReal(
    month: YearMonth,
    x: Dp,
    y: Dp,
    width: Dp,
    arrowWidth: Dp,
    arrowHeight: Dp,
    arrowDrawableId: Int,
    fontSize: androidx.compose.ui.unit.TextUnit,
    zIndex: Float = 0f,
) {
    Row(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .zIndex(zIndex),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = arrowDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .width(arrowWidth)
                .height(arrowHeight),
        )
        Text(
            text = "${month.year}년 ${month.monthValue}월",
            color = Color(0xFFA36C3E),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize * 1.25,
            ),
        )
        Image(
            painter = painterResource(id = arrowDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .rotate(180f)
                .width(arrowWidth)
                .height(arrowHeight),
        )
    }
}

@Composable
private fun TutorialCalendarGridReal(
    month: YearMonth,
    selectedDate: String,
    today: String,
    entryByDate: Map<String, List<CalendarItem>>,
    holidayDates: Set<String>,
    pawStampDrawableId: Int,
    weekCount: Int,
    boardHeaderRatio: Float,
    modifier: Modifier,
) {
    val firstDay = month.atDay(1).dayOfWeek.value % 7
    val firstVisibleDate = month.atDay(1).minusDays(firstDay.toLong())
    val cells = buildList(weekCount * 7) {
        repeat(weekCount * 7) { index ->
            add(firstVisibleDate.plusDays(index.toLong()))
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val headerHeight = availableHeight * boardHeaderRatio
        val gridBodyHeight = availableHeight - headerHeight
        val rowHeight = gridBodyHeight / weekCount
        val cellWidth = availableWidth / 7
        val density = LocalDensity.current
        val fontSize = with(density) { (rowHeight * 0.42f).toSp() }
        val pawWidth = cellWidth * 0.52f
        val pawHeight = rowHeight * 0.55f

        Column(
            modifier = Modifier
                .offset(y = headerHeight)
                .width(availableWidth)
                .height(gridBodyHeight),
        ) {
            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier
                        .width(availableWidth)
                        .height(rowHeight),
                ) {
                    week.forEach { cellDate ->
                        val dateStr = cellDate.toString()
                        val inCurrentMonth = cellDate.month == month.month && cellDate.year == month.year
                        val isToday = dateStr == today
                        val isSelected = dateStr == selectedDate
                        val isHoliday = dateStr in holidayDates
                        val hasEntry = entryByDate[dateStr]?.isNotEmpty() == true
                        val numberColor = when {
                            !inCurrentMonth -> Color(0xFFBFAF9B)
                            isHoliday || cellDate.dayOfWeek == java.time.DayOfWeek.SUNDAY -> Color(0xFFD06A62)
                            cellDate.dayOfWeek == java.time.DayOfWeek.SATURDAY -> Color(0xFF6E9FD8)
                            else -> Color(0xFFA36C3E)
                        }

                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .height(rowHeight),
                        ) {
                            if (isSelected || isToday) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawBehind {
                                            drawRect(
                                                color = Color(0xFFF7E5C3),
                                                topLeft = Offset(0f, 2f),
                                                size = androidx.compose.ui.geometry.Size(size.width, size.height - 2f),
                                            )
                                        },
                                )
                            }
                            Text(
                                text = cellDate.dayOfMonth.toString().padStart(2, '0'),
                                color = numberColor,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 4.dp, top = 2.dp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AppBodyFamily,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = fontSize,
                                ),
                            )
                            if (hasEntry) {
                                Image(
                                    painter = painterResource(id = pawStampDrawableId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .width(pawWidth)
                                        .height(pawHeight),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialCalendarInfoCardReal(
    description: String,
    x: Dp,
    y: Dp,
    width: Dp = 170.dp,
    height: Dp,
    backgroundDrawableId: Int,
    zIndex: Float = 0f,
    textAlignStart: Boolean = false,
    fontScale: Float = 1f,
) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .zIndex(zIndex),
    ) {
        Image(
            painter = painterResource(id = backgroundDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Text(
            text = description,
            color = Color(0xFF5F4730),
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp * fontScale,
            ),
            modifier = if (textAlignStart) {
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
            } else {
                Modifier.align(Alignment.Center)
            },
        )
    }
}

@Composable
private fun TutorialHomeMenuHighlight(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Box(modifier = Modifier.fillMaxSize().zIndex(4f)) {
        TutorialSceneImage(
            R.drawable.paw_button,
            sx(305f),
            sy(40f),
            sx(55f),
            sy(55f),
            zIndex = 4f,
        )
        Column(
            modifier = Modifier
                .offset(x = sx(182f), y = sy(103f))
                .width(sx(178f))
                .zIndex(4f),
            verticalArrangement = Arrangement.spacedBy(sy(8f)),
        ) {
            TutorialMenuCard(label = "프로필", sx = sx, sy = sy)
            TutorialMenuCard(label = "튜토리얼", sx = sx, sy = sy)
            TutorialMenuCard(label = "일기작성", sx = sx, sy = sy)
            TutorialMenuCard(label = "일기장", sx = sx, sy = sy)
            TutorialMenuCard(label = "캘린더", sx = sx, sy = sy)
        }
    }
}

@Composable
private fun TutorialHighlight(
    step: TutorialStep,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    if (step.drawableId == R.drawable.image_15 && step.scene == TutorialScene.HOME) {
        TutorialWallCalendar(
            x = sx(step.x),
            y = sy(step.y),
            width = sx(step.width),
            zIndex = 4f,
        )
    } else if (
        step.scene == TutorialScene.DIARY_WRITE &&
        step.x == 32f &&
        step.y == 382f &&
        step.width == 325f &&
        step.height == 173f
    ) {
        TutorialQuestionHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_WRITE &&
        step.x == 143f &&
        step.y == 705f &&
        step.width == 104f &&
        step.height == 48.1f
    ) {
        TutorialDiaryWriteCenterButtonHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_WRITE &&
        step.x == 47f &&
        step.y == 705f &&
        step.width == 61f &&
        step.height == 48.1f
    ) {
        TutorialDiaryWriteSkipButtonHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_WRITE &&
        step.x == 285f &&
        step.y == 705f &&
        step.width == 61f &&
        step.height == 48.1f
    ) {
        TutorialDiaryWriteDoneButtonHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_RESULT &&
        step.x == 68f &&
        step.y == 194f &&
        step.width == 232f &&
        step.height == 197.5f
    ) {
        Unit
    } else if (
        step.scene == TutorialScene.DIARY_RESULT &&
        step.x == 24f &&
        step.y == 730f &&
        step.width == 324f &&
        step.height == 78f
    ) {
        TutorialDiaryResultButtonsHighlightReal(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_VIEW &&
        step.x == 57f &&
        step.y == 194f &&
        step.width == 274f &&
        step.height == 185f
    ) {
        Unit
    } else if (
        step.scene == TutorialScene.DIARY_VIEW &&
        step.x == 257f &&
        step.y == 37f &&
        step.width == 94f &&
        step.height == 38f
    ) {
        TutorialDiaryViewMoreButtonHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_VIEW &&
        step.x == 28f &&
        step.y == 651.05f &&
        step.width == 334f &&
        step.height == 74f
    ) {
        TutorialDiaryViewScheduleCardHighlight(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.DIARY_VIEW &&
        step.x == 110f &&
        step.y == 731f &&
        step.width == 198f &&
        step.height == 72f
    ) {
        TutorialDiaryViewBottomButtonsHighlightReal(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.HOME &&
        step.x == 28.28f &&
        step.y == 112f
    ) {
        TutorialWallCalendar(
            x = sx(step.x),
            y = sy(step.y),
            width = sx(step.width),
            zIndex = 4f,
        )
    } else if (
        step.scene == TutorialScene.CALENDAR &&
        step.x == 82f &&
        step.y == 106f &&
        step.width == 226f &&
        step.height == 36f
    ) {
        Unit
    } else if (
        step.scene == TutorialScene.CALENDAR &&
        step.x == 36f &&
        step.y == 154f &&
        step.width == 318f &&
        step.height == 254f
    ) {
        Unit
    } else if (
        step.scene == TutorialScene.CALENDAR &&
        step.x == 16f &&
        step.y == 420f &&
        step.width == 346f &&
        step.height == 368f
    ) {
        TutorialCalendarBottomHighlightReal(sx = sx, sy = sy)
    } else if (
        step.scene == TutorialScene.HOME_MENU &&
        step.x == 182f &&
        step.y == 32f &&
        step.width == 178f &&
        step.height == 446f
    ) {
        TutorialHomeMenuHighlight(sx = sx, sy = sy)
    } else if (step.drawableId != 0) {
        TutorialSceneImage(
            drawableId = step.drawableId,
            x = sx(step.x),
            y = sy(step.y),
            width = sx(step.width),
            height = sy(step.height),
            zIndex = 4f,
        )
    }
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(
                if (
                    step.scene == TutorialScene.DIARY_VIEW &&
                    step.x == 57f &&
                    step.y == 194f &&
                    step.width == 274f &&
                    step.height == 185f
                ) {
                    6f
                } else {
                    5f
                }
            )
    ) {
        var left = size.width * (step.x / tutorialCanvasWidth)
        var top = size.height * (step.y / tutorialCanvasHeight)
        var width = size.width * (step.width / tutorialCanvasWidth)
        val height = size.height * (step.height / tutorialCanvasHeight)
        val isCalendarHeaderHighlight = isTutorialPage14(step)
        if (isCalendarHeaderHighlight) {
            val horizontalInset = size.width * (5f / tutorialCanvasWidth)
            val verticalOffset = size.height * (7f / tutorialCanvasHeight)
            left -= horizontalInset
            top += verticalOffset
            width += horizontalInset * 2f
        }
        val radius = androidx.compose.ui.geometry.CornerRadius(
            x = (width.coerceAtMost(height) * 0.18f).coerceIn(18f, 28f),
            y = (width.coerceAtMost(height) * 0.18f).coerceIn(18f, 28f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(left - 10f, top - 10f),
            size = androidx.compose.ui.geometry.Size(width + 20f, height + 20f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left - 8f, top - 8f),
            size = androidx.compose.ui.geometry.Size(width + 16f, height + 16f),
            cornerRadius = radius,
            style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))),
        )
    }
}

@Composable
private fun TutorialBubble(
    step: TutorialStep,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f),
    ) {
        val density = LocalDensity.current
        val bubbleMaxWidth = sx(step.bubbleWidth)
        var measuredBubbleSize by remember(step.description) { mutableStateOf(IntSize.Zero) }
        val measuredBubbleWidth = with(density) { measuredBubbleSize.width.toDp() }
        val measuredBubbleHeight = with(density) { measuredBubbleSize.height.toDp() }
        val bubbleWidth = measuredBubbleWidth.takeIf { measuredBubbleSize.width > 0 } ?: bubbleMaxWidth
        val bubbleHeight = measuredBubbleHeight.takeIf { measuredBubbleSize.height > 0 } ?: 120.dp
        val desiredBubbleX = sx(step.bubbleX)
        val desiredBubbleY = sy(step.bubbleY)
        val targetX = sx(step.x)
        val targetY = sy(step.y)
        val targetWidth = sx(step.width)
        val targetHeight = sy(step.height)
        val horizontalMargin = 12.dp
        val verticalMargin = 16.dp
        val maxBubbleX = (maxWidth - bubbleWidth - horizontalMargin).coerceAtLeast(horizontalMargin)
        val maxBubbleY = (maxHeight - bubbleHeight - verticalMargin).coerceAtLeast(verticalMargin)
        val desiredClampedX = desiredBubbleX.coerceIn(horizontalMargin, maxBubbleX)
        val desiredClampedY = desiredBubbleY.coerceIn(verticalMargin, maxBubbleY)
        val overlapsTarget =
            desiredClampedX < targetX + targetWidth &&
                desiredClampedX + bubbleWidth > targetX &&
                desiredClampedY < targetY + targetHeight &&
                desiredClampedY + bubbleHeight > targetY
        val bubbleY = if (isTutorialPage6(step) || isTutorialPage10(step)) {
            (targetY + targetHeight + 18.dp).coerceAtMost(maxBubbleY)
        } else if (overlapsTarget) {
            val aboveY = (targetY - bubbleHeight - 18.dp).coerceAtLeast(verticalMargin)
            val belowY = (targetY + targetHeight + 18.dp).coerceAtMost(maxBubbleY)
            if (aboveY > verticalMargin || targetY > maxHeight / 2) aboveY else belowY
        } else {
            desiredClampedY
        }
        val centeredX = ((maxWidth - bubbleWidth) / 2f).coerceIn(horizontalMargin, maxBubbleX)
        val leftX = (targetX - bubbleWidth - 18.dp).coerceIn(horizontalMargin, maxBubbleX)
        val rightX = (targetX + targetWidth + 18.dp).coerceIn(horizontalMargin, maxBubbleX)
        val xCandidates = listOf(centeredX, desiredClampedX, leftX, rightX).distinctBy { it.value }
        val bubbleX = xCandidates
            .filter { candidateX ->
                val overlapsAtCandidate =
                    candidateX < targetX + targetWidth &&
                        candidateX + bubbleWidth > targetX &&
                        bubbleY < targetY + targetHeight &&
                        bubbleY + bubbleHeight > targetY
                !overlapsAtCandidate
            }
            .minByOrNull { candidateX -> kotlin.math.abs(candidateX.value - centeredX.value) }
            ?: centeredX

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(10f),
        ) {
            val bubbleLeft = with(density) { bubbleX.toPx() }
            val bubbleTop = with(density) { bubbleY.toPx() }
            val bubbleWidthPx = with(density) { bubbleWidth.toPx() }
            val bubbleHeightPx = with(density) { bubbleHeight.toPx() }
            val targetRect = Rect(
                left = size.width * (step.x / tutorialCanvasWidth),
                top = size.height * (step.y / tutorialCanvasHeight),
                right = size.width * ((step.x + step.width) / tutorialCanvasWidth),
                bottom = size.height * ((step.y + step.height) / tutorialCanvasHeight),
            )
            val bubbleRect = Rect(
                left = bubbleLeft,
                top = bubbleTop,
                right = bubbleLeft + bubbleWidthPx,
                bottom = bubbleTop + bubbleHeightPx,
            )
            val start = insetTowardCenter(
                point = nearestEdgePoint(targetRect, bubbleRect.center),
                rect = targetRect,
                fraction = step.connectorInsetFraction,
            )
            val end = nearestEdgePoint(bubbleRect, targetRect.center)

            drawLine(
                color = tutorialBubbleColor,
                start = start,
                end = end,
                strokeWidth = 15f,
                cap = StrokeCap.Round,
            )
        }

        Box(
            modifier = Modifier
                .zIndex(11f)
                .offset(x = bubbleX, y = bubbleY)
                .widthIn(max = bubbleMaxWidth)
                .wrapContentHeight()
                .drawBehind {
                    drawPath(
                        path = createWobbleRectPath(
                            left = 3f,
                            top = 3f,
                            width = size.width - 6f,
                            height = size.height - 6f,
                            wiggleFrequency = tutorialBubbleWiggleFrequency,
                            wiggleAmount = tutorialBubbleWiggleAmount,
                            smoothness = tutorialBubbleSmoothness,
                        ),
                        color = tutorialBubbleColor,
                        style = Stroke(
                            width = 30f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
                .onGloballyPositioned { measuredBubbleSize = it.size },
        ) {
            Text(
                text = step.description,
                color = tutorialBubbleColor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 40.sp,
                ),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            )
        }
    }
}

private fun nearestEdgePoint(rect: Rect, target: Offset): Offset {
    val clampedX = target.x.coerceIn(rect.left, rect.right)
    val clampedY = target.y.coerceIn(rect.top, rect.bottom)
    val candidates = listOf(
        Offset(clampedX, rect.top),
        Offset(clampedX, rect.bottom),
        Offset(rect.left, clampedY),
        Offset(rect.right, clampedY),
    )
    return candidates.minByOrNull { candidate ->
        val dx = candidate.x - target.x
        val dy = candidate.y - target.y
        (dx * dx) + (dy * dy)
    } ?: rect.center
}

private fun insetTowardCenter(
    point: Offset,
    rect: Rect,
    fraction: Float,
): Offset {
    val center = rect.center
    return Offset(
        x = point.x + ((center.x - point.x) * fraction),
        y = point.y + ((center.y - point.y) * fraction),
    )
}

private fun createWobbleRectPath(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    wiggleFrequency: Float,
    wiggleAmount: Float,
    smoothness: Float,
): Path {
    val amplitude = width.coerceAtMost(height) * 0.028f * wiggleAmount
    val horizontalSegments = (10 + (8 * wiggleFrequency)).toInt().coerceAtLeast(10)
    val verticalSegments = (6 + (6 * wiggleFrequency)).toInt().coerceAtLeast(6)
    val points = mutableListOf<Offset>()

    for (index in 0..horizontalSegments) {
        val progress = index / horizontalSegments.toFloat()
        points += Offset(
            x = left + (width * progress),
            y = top + (sin(progress * PI.toFloat() * 3f) * amplitude),
        )
    }

    for (index in 1..verticalSegments) {
        val progress = index / verticalSegments.toFloat()
        points += Offset(
            x = left + width + (sin(progress * PI.toFloat() * 2.5f) * amplitude),
            y = top + (height * progress),
        )
    }

    for (index in 1..horizontalSegments) {
        val progress = index / horizontalSegments.toFloat()
        points += Offset(
            x = left + width - (width * progress),
            y = top + height + (sin(progress * PI.toFloat() * 3.2f) * amplitude),
        )
    }

    for (index in 1 until verticalSegments) {
        val progress = index / verticalSegments.toFloat()
        points += Offset(
            x = left + (sin(progress * PI.toFloat() * 2.7f) * amplitude),
            y = top + height - (height * progress),
        )
    }

    val path = Path()
    path.moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val previous = points[index - 1]
        val current = points[index]
        val mid = Offset(
            x = previous.x + (current.x - previous.x) * smoothness,
            y = previous.y + (current.y - previous.y) * smoothness,
        )
        path.quadraticBezierTo(previous.x, previous.y, mid.x, mid.y)
    }
    path.close()
    return path
}

private enum class ArrowDirection { Left, Right }

@Composable
private fun TutorialArrowButton(
    modifier: Modifier = Modifier,
    direction: ArrowDirection,
    onClick: () -> Unit,
) {
    val triangleShape = GenericShape { size, _ ->
        if (direction == ArrowDirection.Left) {
            moveTo(size.width, 0f)
            lineTo(0f, size.height / 2f)
            lineTo(size.width, size.height)
        } else {
            moveTo(0f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(0f, size.height)
        }
        close()
    }

    Box(
        modifier = modifier
            .size(28.dp)
            .background(Color(0xFFF7EEDF), triangleShape)
            .border(1.5.dp, Color(0xFFD6B788), triangleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}
