package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarDayRes
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.AddCalendarEventDialog
import com.dailylog.ui.CalendarDayState
import com.dailylog.ui.components.AppBodyFamily
import java.time.LocalDate
import java.time.YearMonth

private const val figmaCalendarWidth = 390f
private const val figmaCalendarHeight = 844f

@Composable
fun CustomCalendarScreen(
    month: YearMonth,
    entries: List<CalendarItem>,
    dayState: CalendarDayState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDay: (String) -> Unit,
    onViewEntry: (String) -> Unit,
    onCreateEvent: (CalendarEventReq) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var showAddDialog by remember { mutableStateOf(false) }
    val today = LocalDate.now().toString()
    val entryByDate = remember(entries) { entries.groupBy { it.date } }
    val context = LocalContext.current
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val weekCount = maxOf(5, ((firstDayOffset + month.lengthOfMonth()) + 6) / 7)

    val calendarBackButton = remember { resolveDrawableId(context, "calendar_back_button", R.drawable.back_icon1) }
    val calendarBoard = remember { resolveDrawableId(context, "calendar_grid_board", R.drawable.signup1_progress_bg) }
    val calendarBoardFiveRows = remember { resolveDrawableId(context, "calendar_grid_board_five_rows", calendarBoard) }
    val calendarNavArrow = remember { resolveDrawableId(context, "calendar_nav_arrow", R.drawable.arrow_down_button) }
    val pawStamp = remember { resolveDrawableId(context, "paw_stamp", R.drawable.active_footprint) }
    val diaryComposeButton = remember { resolveDrawableId(context, "diary_compose_button", R.drawable.diary_write_menu_icon) }
    val calendarAddButton = remember { resolveDrawableId(context, "calendar_add_button", R.drawable.profile_menu_icon) }
    val calendarScheduleCard = remember { resolveDrawableId(context, "calendar_schedule_card", R.drawable.signup1_bg_table) }
    val calendarSpeechBubble = remember { resolveDrawableId(context, "calendar_speech_bubble", R.drawable.lightbrownbox) }

    LaunchedEffect(Unit) {
        onDay(selectedDate)
    }

    if (showAddDialog) {
        AddCalendarEventDialog(
            initialDate = selectedDate,
            onSave = {
                onCreateEvent(it)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / figmaCalendarWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / figmaCalendarHeight)).dp

        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        SceneButton(
            drawableId = calendarBackButton,
            contentDescription = "뒤로가기",
            x = sx(18f),
            y = sy(14f),
            width = sx(38f),
            height = sy(38f),
            onClick = onBack,
            zIndex = 2f,
        )

        Image(
            painter = painterResource(id = if (weekCount == 5) calendarBoardFiveRows else calendarBoard),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(3f), y = sy(76f))
                .width(sx(384f))
                .height(if (weekCount == 5) sy(276f) else sy(312f)),
        )

        MonthHeader(
            month = month,
            onPrev = onPrev,
            onNext = onNext,
            x = sx(120f),
            y = sy(84f),
            width = sx(150f),
            arrowWidth = sx(22f),
            arrowHeight = sy(26f),
            arrowDrawableId = calendarNavArrow,
        )

        CalendarGrid(
            month = month,
            selectedDate = selectedDate,
            today = today,
            entryByDate = entryByDate,
            pawStampDrawableId = pawStamp,
            weekCount = weekCount,
            modifier = Modifier
                .offset(x = sx(26f), y = if (weekCount == 5) sy(144f) else sy(153f))
                .width(sx(341f))
                .height(if (weekCount == 5) sy(183f) else sy(210f)),
            onSelectDate = { date ->
                selectedDate = date
                onDay(date)
            },
        )

        val selectedEvents = (dayState as? CalendarDayState.Ready)?.day?.events.orEmpty()
        val selectedDiaries = (dayState as? CalendarDayState.Ready)?.day?.diaries.orEmpty()

        Column(
            modifier = Modifier
                .offset(x = sx(6f), y = sy(364f))
                .width(sx(378f))
                .height(sy(250f))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(sy(10f)),
        ) {
            when {
                dayState is CalendarDayState.Loading -> {
                    Box(
                        modifier = Modifier
                            .width(sx(378f))
                            .height(sy(110f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                selectedEvents.isEmpty() -> {
                    EmptyScheduleBubble(
                        message = if (selectedDiaries.isNotEmpty()) "이 날짜에는 일기만 있어요" else "선택한 날짜의 일정이 없어요",
                        x = 0.dp,
                        y = 0.dp,
                        width = sx(200f),
                        height = sy(74f),
                        backgroundDrawableId = calendarSpeechBubble,
                    )
                }

                else -> {
                    selectedEvents.forEach { event ->
                        ScheduleCard(
                            timeText = event.startTime.ifBlank { "00:00" },
                            titleText = event.title,
                            x = 0.dp,
                            y = 0.dp,
                            width = sx(378f),
                            height = sy(88f),
                            onDelete = { onDeleteEvent(event.eventId) },
                            backgroundDrawableId = calendarScheduleCard,
                        )
                    }
                }
            }
        }

        Image(
            painter = painterResource(id = R.drawable.rug),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = -sy(22f))
                .width(sx(376f))
                .height(sy(150f)),
        )

        SceneButton(
            drawableId = R.drawable.cat,
            contentDescription = null,
            x = sx(44f),
            y = sy(659f),
            width = sx(85f),
            height = sy(118f),
            onClick = {},
        )

        SceneButton(
            drawableId = diaryComposeButton,
            contentDescription = "일기 보기",
            x = sx(151f),
            y = sy(676f),
            width = sx(71f),
            height = sy(73f),
            onClick = {
                selectedDiaries.firstOrNull()?.let { onViewEntry(it.entryId) }
            },
        )

        SceneButton(
            drawableId = calendarAddButton,
            contentDescription = "일정 추가",
            x = sx(267f),
            y = sy(674f),
            width = sx(74f),
            height = sy(77f),
            onClick = { showAddDialog = true },
        )
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    x: Dp,
    y: Dp,
    width: Dp,
    arrowWidth: Dp,
    arrowHeight: Dp,
    arrowDrawableId: Int,
) {
    Row(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarArrowButton(
            drawableId = arrowDrawableId,
            rotateDegrees = 0f,
            width = arrowWidth,
            height = arrowHeight,
            onClick = onPrev,
        )
        Text(
            text = "${month.year}년 ${month.monthValue}월",
            color = Color(0xFF4B3A29),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
            ),
        )
        CalendarArrowButton(
            drawableId = arrowDrawableId,
            rotateDegrees = 180f,
            width = arrowWidth,
            height = arrowHeight,
            onClick = onNext,
        )
    }
}

@Composable
private fun CalendarArrowButton(
    drawableId: Int,
    rotateDegrees: Float,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .rotate(rotateDegrees)
            .width(width)
            .height(height),
    )
}

@Composable
private fun CalendarGrid(
    month: YearMonth,
    selectedDate: String,
    today: String,
    entryByDate: Map<String, List<CalendarItem>>,
    pawStampDrawableId: Int,
    weekCount: Int,
    modifier: Modifier,
    onSelectDate: (String) -> Unit,
) {
    val firstDay = month.atDay(1).dayOfWeek.value % 7
    val firstVisibleDate = month.atDay(1).minusDays(firstDay.toLong())
    val cells = buildList(weekCount * 7) {
        repeat(weekCount * 7) { index ->
            add(firstVisibleDate.plusDays(index.toLong()))
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val cellWidth = maxWidth / 7
        val cellHeight = maxHeight / weekCount
        val density = LocalDensity.current
        val numberOffsetX = cellWidth * 0.1f
        val numberOffsetY = cellHeight * 0.06f
        val pawOffsetX = cellWidth * 0.43f
        val pawOffsetY = cellHeight * 0.16f
        val pawWidth = cellWidth * 0.52f
        val pawHeight = cellHeight * 0.74f
        val fontSize = with(density) { (cellHeight * 0.42f).toSp() }

        Column(modifier = Modifier.fillMaxSize()) {
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { cellDate ->
                        val dateStr = cellDate.toString()
                        val inCurrentMonth = cellDate.month == month.month && cellDate.year == month.year
                        val isSelected = dateStr == selectedDate
                        val isToday = dateStr == today
                        val hasEntry = entryByDate[dateStr]?.isNotEmpty() == true

                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .height(cellHeight)
                                .clickable(
                                    enabled = inCurrentMonth,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    if (inCurrentMonth) onSelectDate(dateStr)
                                },
                        ) {
                            if (isSelected || isToday) {
                                Box(
                                    modifier = Modifier
                                        .width(cellWidth)
                                        .height(cellHeight)
                                        .background(
                                            color = if (isSelected) Color(0xFFA9D8D4) else Color(0xFFF7E5C3)
                                        )
                                )
                            }
                            Text(
                                text = cellDate.dayOfMonth.toString().padStart(2, '0'),
                                color = if (inCurrentMonth) Color(0xFF5C4834) else Color(0xFFBFAF9B),
                                modifier = Modifier.offset(x = numberOffsetX, y = numberOffsetY),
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
                                        .offset(x = pawOffsetX, y = pawOffsetY)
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
private fun ScheduleCard(
    timeText: String,
    titleText: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onDelete: () -> Unit,
    backgroundDrawableId: Int,
) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height),
    ) {
        Image(
            painter = painterResource(id = backgroundDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Text(
            text = timeText,
            modifier = Modifier.offset(x = 22.dp, y = 24.dp),
            color = Color(0xFF1E1A16),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Black,
            ),
        )
        Text(
            text = titleText,
            modifier = Modifier
                .offset(x = 157.dp, y = 24.dp)
                .width(170.dp),
            color = Color(0xFF1E1A16),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Black,
            ),
        )
        Text(
            text = "삭제",
            modifier = Modifier
                .offset(x = 322.dp, y = 52.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDelete,
                ),
            color = Color(0xFFBE8F55),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AppBodyFamily),
        )
    }
}

@Composable
private fun EmptyScheduleBubble(
    message: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    backgroundDrawableId: Int,
) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height),
    ) {
        Image(
            painter = painterResource(id = backgroundDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Text(
            text = message,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
            color = Color(0xFF6C5A49),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily),
        )
    }
}

@Composable
private fun SceneButton(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    zIndex: Float = 0f,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(zIndex)
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

private fun resolveDrawableId(context: android.content.Context, name: String, fallback: Int): Int {
    val resolved = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (resolved != 0) resolved else fallback
}

@Preview(name = "Custom Calendar (19.5:9)", showBackground = true, device = "spec:width=390dp,height=845dp,dpi=420")
@Preview(name = "Custom Calendar (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Custom Calendar (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CustomCalendarScreenPreview() {
    CustomCalendarScreen(
        month = YearMonth.of(2026, 3),
        entries = listOf(
            CalendarItem(
                date = "2026-03-15",
                entryId = "entry-1",
                title = "샘플 일기",
                dominantEmotion = "happiness",
            )
        ),
        dayState = CalendarDayState.Ready(
            CalendarDayRes(
                date = "2026-03-15",
                diaries = listOf(
                    DiaryEntryRes(
                        entryId = "entry-1",
                        title = "샘플 일기",
                        content = "프리뷰용 일기 내용입니다.",
                        dominantEmotion = "happiness",
                        createdAt = "2026-03-15T09:00:00",
                    )
                ),
                events = listOf(
                    CalendarEventRes(
                        eventId = "event-1",
                        dateLocal = "2026-03-15",
                        title = "일정 제목",
                        startTime = "00:00",
                    ),
                    CalendarEventRes(
                        eventId = "event-2",
                        dateLocal = "2026-03-15",
                        title = "다음 일정",
                        startTime = "13:30",
                    ),
                ),
            )
        ),
        onPrev = {},
        onNext = {},
        onDay = {},
        onViewEntry = {},
        onCreateEvent = {},
        onDeleteEvent = {},
        onBack = {},
    )
}
