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
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import java.time.DayOfWeek
import java.time.YearMonth

private const val figmaCalendarWidth = 390f
private const val figmaCalendarHeight = 844f

@Composable
fun CustomCalendarScreen(
    month: YearMonth,
    entries: List<CalendarItem>,
    holidayDates: Set<String>,
    holidayNames: Map<String, String>,
    dayState: CalendarDayState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDay: (String) -> Unit,
    onViewEntry: (String) -> Unit,
    onWriteDiary: () -> Unit,
    onCreateEvent: (CalendarEventReq) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var manualMessage by remember { mutableStateOf<String?>(null) }
    val today = LocalDate.now().toString()
    val entryByDate = remember(entries) { entries.groupBy { it.date } }
    val context = LocalContext.current
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val weekCount = maxOf(5, ((firstDayOffset + month.lengthOfMonth()) + 6) / 7)

    val calendarBackButton = remember { resolveDrawableId(context, "calendar_back_button", R.drawable.back_icon1) }
    val wallCalendar = remember { resolveDrawableId(context, "calendar_background", R.drawable.calendar_background) }
    val calendarBoard = remember { resolveDrawableId(context, "calendar_grid_six_rows", R.drawable.calendar_grid_six_rows) }
    val calendarBoardFiveRows = remember { resolveDrawableId(context, "calendar_grid_five_rows", R.drawable.calendar_grid_five_rows) }
    val calendarNavArrow = remember { resolveDrawableId(context, "calendar_nav_arrow", R.drawable.arrow_down_button) }
    val pawStamp = remember { resolveDrawableId(context, "paw_stamp", R.drawable.active_footprint) }
    val diaryComposeButton = remember { resolveDrawableId(context, "diary_compose_button", R.drawable.diary_write_menu_icon) }
    val calendarAddButton = remember { resolveDrawableId(context, "calendar_add_button", R.drawable.profile_menu_icon) }
    val calendarScheduleCard = remember { resolveDrawableId(context, "calendar_schedule_card", R.drawable.wood_table_background) }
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
        val topSectionOffsetY = maxHeight * 0.02f
        val calendarGridX = sx(25.5f)
        val calendarGridY = sy(140f) + topSectionOffsetY
        val calendarGridWidth = sx(341f)
        val calendarGridHeight = sy(184f)
        val calendarBoardY = sy(117f) + topSectionOffsetY
        val calendarBoardHeight = sy(210f)
        val monthHeaderFontSize = sy(14f).value.sp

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
            y = sy(14f) + topSectionOffsetY,
            width = sx(38f),
            height = sy(38f),
            onClick = onBack,
            zIndex = 2f,
        )

        Box(
            modifier = Modifier
                .offset(x = sx(3f), y = sy(74f) + topSectionOffsetY)
                .width(sx(384f))
                .height(sy(277f))
                .zIndex(0f),
        ) {
            Image(
                painter = painterResource(id = wallCalendar),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }

        MonthHeader(
            month = month,
            onPrev = onPrev,
            onNext = onNext,
            x = sx(120f),
            y = sy(84f) + topSectionOffsetY,
            width = sx(150f),
            arrowWidth = sx(22f),
            arrowHeight = sy(26f),
            arrowDrawableId = calendarNavArrow,
            fontSize = monthHeaderFontSize,
            zIndex = 2f,
        )

        CalendarGrid(
            month = month,
            selectedDate = selectedDate,
            today = today,
            entryByDate = entryByDate,
            holidayDates = holidayDates,
            pawStampDrawableId = pawStamp,
            weekCount = weekCount,
            drawHighlight = true,
            drawContent = false,
            modifier = Modifier
                .offset(x = calendarGridX, y = calendarGridY)
                .width(calendarGridWidth)
                .height(calendarGridHeight)
                .zIndex(0.5f),
            onSelectDate = { date ->
                selectedDate = date
                manualMessage = null
                onDay(date)
            },
        )

        Image(
            painter = painterResource(id = if (weekCount == 5) calendarBoardFiveRows else calendarBoard),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = calendarGridX, y = calendarBoardY)
                .width(calendarGridWidth)
                .height(calendarBoardHeight)
                .zIndex(1f),
        )

        CalendarGrid(
            month = month,
            selectedDate = selectedDate,
            today = today,
            entryByDate = entryByDate,
            holidayDates = holidayDates,
            pawStampDrawableId = pawStamp,
            weekCount = weekCount,
            drawHighlight = false,
            drawContent = true,
            modifier = Modifier
                .offset(x = calendarGridX, y = calendarGridY)
                .width(calendarGridWidth)
                .height(calendarGridHeight)
                .zIndex(2f),
            onSelectDate = { date ->
                selectedDate = date
                manualMessage = null
                onDay(date)
            },
        )

        val selectedEvents = (dayState as? CalendarDayState.Ready)?.day?.events.orEmpty()
        val selectedDiaries = (dayState as? CalendarDayState.Ready)?.day?.diaries.orEmpty()
        val selectedHolidayName = holidayNames[selectedDate]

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
                    Box(
                        modifier = Modifier
                            .width(sx(378f))
                            .height(sy(1f)),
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

        if (dayState !is CalendarDayState.Loading && selectedEvents.isEmpty()) {
            EmptyScheduleBubble(
                message = when {
                    !manualMessage.isNullOrBlank() -> manualMessage.orEmpty()
                    !selectedHolidayName.isNullOrBlank() -> "$selectedHolidayName 공휴일이에요"
                    selectedDiaries.isNotEmpty() -> "이 날짜에는 일기만 있어요"
                    else -> "선택한 날짜의 일정이 없어요"
                },
                x = sx(97f),
                y = sy(610f),
                width = sx(182f),
                height = sy(76f),
                backgroundDrawableId = calendarSpeechBubble,
                zIndex = 1.2f,
            )
        }

        SceneButton(
            drawableId = diaryComposeButton,
            contentDescription = "일기 보기",
            x = sx(151f),
            y = sy(676f),
            width = sx(71f),
            height = sy(73f),
            onClick = {
                when {
                    selectedDiaries.isNotEmpty() -> {
                        selectedDiaries.firstOrNull()?.let { onViewEntry(it.entryId) }
                    }
                    selectedDate == today -> {
                        manualMessage = null
                        onWriteDiary()
                    }
                    runCatching { LocalDate.parse(selectedDate) }.getOrNull()?.isAfter(LocalDate.parse(today)) == true -> {
                        manualMessage = "아직 오지 않은 날의 일기는 작성할 수 없습니다"
                    }
                    else -> {
                        manualMessage = "지난 날의 일기는 작성하지 못합니다"
                    }
                }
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
                fontSize = fontSize*1.25,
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
    holidayDates: Set<String>,
    pawStampDrawableId: Int,
    weekCount: Int,
    drawHighlight: Boolean,
    drawContent: Boolean,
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
                        val isHoliday = dateStr in holidayDates
                        val numberColor = when {
                            !inCurrentMonth -> Color(0xFFBFAF9B)
                            isHoliday || cellDate.dayOfWeek == DayOfWeek.SUNDAY -> Color(0xFFD06A62)
                            cellDate.dayOfWeek == DayOfWeek.SATURDAY -> Color(0xFF6E9FD8)
                            else -> Color(0xFF5C4834)
                        }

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
                            if (drawHighlight && (isSelected || isToday)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawBehind {
                                            drawRect(
                                                color = if (isSelected) Color(0xFFA9D8D4) else Color(0xFFF7E5C3),
                                                topLeft = Offset.Zero,
                                                size = Size(size.width, size.height),
                                            )
                                        }
                                )
                            }
                            if (drawContent) {
                                Text(
                                    text = cellDate.dayOfMonth.toString().padStart(2, '0'),
                                    color = numberColor,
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
    zIndex: Float = 0f,
) {
    val textOffsetY = (-12).dp
    Box(
        modifier = Modifier
            .zIndex(zIndex)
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
                .offset(y = textOffsetY)
                .padding(horizontal = 8.dp),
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

private fun resolveDrawableId(_context: android.content.Context, name: String, fallback: Int): Int {
    return when (name) {
        "calendar_back_button" -> R.drawable.back_icon1
        "calendar_background" -> R.drawable.calendar_background
        "calendar_grid_six_rows" -> R.drawable.calendar_grid_six_rows
        "calendar_grid_five_rows" -> R.drawable.calendar_grid_five_rows
        "calendar_nav_arrow" -> R.drawable.arrow_down_button
        "paw_stamp" -> R.drawable.active_footprint
        "diary_compose_button" -> R.drawable.diary_write_menu_icon
        "calendar_add_button" -> R.drawable.profile_menu_icon
        "calendar_schedule_card" -> R.drawable.wood_table_background
        "calendar_speech_bubble" -> R.drawable.lightbrownbox
        else -> fallback
    }
}

@Preview(name = "Custom Calendar (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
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
        holidayDates = setOf("2026-03-01"),
        holidayNames = mapOf("2026-03-01" to "삼일절"),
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
                events = emptyList(),
            )
        ),
        onPrev = {},
        onNext = {},
        onDay = {},
        onViewEntry = {},
        onWriteDiary = {},
        onCreateEvent = {},
        onDeleteEvent = {},
        onBack = {},
    )
}
