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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Constraints
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarDayRes
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarEventReq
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
private const val calendarBackgroundAspectRatio = 560f / 521f
private const val calendarBoardWidthRatio = 528f / 560f
private const val calendarBoardFiveRowsAspectRatio = 528f / 423f
private const val calendarBoardSixRowsAspectRatio = 528f / 422f
private const val calendarBoardFiveRowsHeaderRatio = 34f / 423f
private const val calendarBoardSixRowsHeaderRatio = 34f / 422f
private const val calendarVerticalShift = 9f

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
    onUpdateEvent: (String, CalendarEventReq) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventRes?>(null) }
    var manualMessage by remember { mutableStateOf<String?>(null) }
    val today = LocalDate.now().toString()
    val entryByDate = remember(entries) { entries.groupBy { it.date } }
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val weekCount = maxOf(5, ((firstDayOffset + month.lengthOfMonth()) + 6) / 7)
    val openAddDialog = { showAddDialog = true }
    val closeAddDialog = { showAddDialog = false }

    val calendarBackButton = remember { resolveDrawableId("calendar_back_button", R.drawable.calendar_back_button) }
    val calendarWallpaperBackground = remember {
        resolveDrawableId("calendar_wallpaper_background", R.drawable.calendar_wallpaper_background)
    }
    val wallCalendar = remember { resolveDrawableId("calendar_background", R.drawable.image_15) }
    val calendarBoard = remember { resolveDrawableId("calendar_grid_six_rows", R.drawable.image_17) }
    val calendarBoardFiveRows = remember { resolveDrawableId("calendar_grid_five_rows", R.drawable.image_16) }
    val calendarNavArrow = remember { resolveDrawableId("calendar_nav_arrow", R.drawable.calendar_nav_arrow) }
    val pawStamp = remember { resolveDrawableId("paw_stamp", R.drawable.paw_stamp) }
    val calendarAddButton = remember { resolveDrawableId("calendar_add_button", R.drawable.calendar_add_button) }
    val calendarScheduleCard = remember { resolveDrawableId("calendar_schedule_card", R.drawable.calendar_schedule_card) }
    val diaryPaperButton = remember { resolveDrawableId("calendar_event_popup_paper", R.drawable.calendar_event_popup_paper) }
    val calendarInfoPaper = remember { resolveDrawableId("signup1_progress_bg", R.drawable.signup1_progress_bg) }

    LaunchedEffect(Unit) {
        onDay(selectedDate)
    }

    if (showAddDialog) {
        AddCalendarEventDialog(
            initialDate = selectedDate,
            onSave = {
                onCreateEvent(it)
                closeAddDialog()
            },
            onDismiss = closeAddDialog,
        )
    }

    editingEvent?.let { event ->
        AddCalendarEventDialog(
            initialDate = event.dateLocal,
            initialTitle = event.title,
            initialHasSpecificTime = event.startTime.isNotBlank(),
            initialStartTime = event.startTime,
            onDelete = {
                onDeleteEvent(event.eventId)
                editingEvent = null
            },
            onSave = {
                onUpdateEvent(event.eventId, it)
                editingEvent = null
            },
            onDismiss = { editingEvent = null },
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
        val calendarBackgroundWidth = maxWidth * 0.90f
        val calendarBackgroundHeight = calendarBackgroundWidth / calendarBackgroundAspectRatio
        val calendarBackgroundX = maxWidth * 0.05f
        val calendarBackgroundY = sy(74f + calendarVerticalShift) + topSectionOffsetY
        val calendarGridWidth = calendarBackgroundWidth * calendarBoardWidthRatio
        val calendarBoardAspectRatio =
            if (weekCount <= 5) calendarBoardFiveRowsAspectRatio else calendarBoardSixRowsAspectRatio
        val calendarBoardHeaderRatio =
            if (weekCount <= 5) calendarBoardFiveRowsHeaderRatio else calendarBoardSixRowsHeaderRatio
        val calendarGridHeight = calendarGridWidth / calendarBoardAspectRatio
        val calendarGridX = calendarBackgroundX + (calendarBackgroundWidth - calendarGridWidth) / 2
        val calendarGridY = calendarBackgroundY + calendarBackgroundHeight * 0.16f
        val monthHeaderFontSize = sy(14f).value.sp

        Image(
            painter = painterResource(id = calendarWallpaperBackground),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        SceneButton(
            drawableId = calendarBackButton,
            contentDescription = "뒤로가기",
            x = sx(18f),
            y = sy(36f) + topSectionOffsetY,
            width = sx(38f),
            height = sy(38f),
            onClick = onBack,
            zIndex = 2f,
        )

        Box(
            modifier = Modifier
                .offset(x = calendarBackgroundX, y = calendarBackgroundY)
                .width(calendarBackgroundWidth)
                .height(calendarBackgroundHeight)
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
            x = calendarBackgroundX + calendarBackgroundWidth * 0.18f,
            y = calendarBackgroundY + calendarBackgroundHeight * 0.07f,
            width = calendarBackgroundWidth * 0.64f,
            arrowWidth = sx(16.83f),
            arrowHeight = sy(19.89f),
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
            boardHeaderRatio = calendarBoardHeaderRatio,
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
            painter = painterResource(id = if (weekCount <= 5) calendarBoardFiveRows else calendarBoard),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = calendarGridX, y = calendarGridY)
                .width(calendarGridWidth)
                .height(calendarGridHeight)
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
            boardHeaderRatio = calendarBoardHeaderRatio,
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
        val selectedDateLabel = remember(selectedDate) {
            runCatching {
                LocalDate.parse(selectedDate).let { "${it.year}년 ${it.monthValue}월 ${it.dayOfMonth}일" }
            }.getOrDefault(selectedDate)
        }
        val calendarInfoTitle = when {
            !manualMessage.isNullOrBlank() -> "안내"
            !selectedHolidayName.isNullOrBlank() -> "기념일"
            else -> "날짜"
        }
        val calendarInfoMessage = normalizedManualMessage(manualMessage)
            ?: selectedHolidayName
            ?: selectedDateLabel

        Column(
            modifier = Modifier
                .offset(x = sx(15f), y = sy(476f))
                .width(sx(355f))
                .height(sy(230f))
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
                            timeText = event.startTime.ifBlank { "종일" },
                            titleText = event.title,
                            x = 0.dp,
                            y = 0.dp,
                            width = sx(378f),
                            height = sy(70.4f),
                            onClick = { editingEvent = event },
                            backgroundDrawableId = calendarScheduleCard,
                        )
                    }
                }
            }
        }

        PaperTextButton(
            text = if (selectedDiaries.isNotEmpty()) "일기 보기" else "일기 작성",
            x = sx(230f),
            y = sy(720f),
            width = sx(125f),
            height = sy(55f),
            backgroundDrawableId = diaryPaperButton,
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
            zIndex = 1.05f,
        )

        if (!calendarInfoTitle.isNullOrBlank() && !calendarInfoMessage.isNullOrBlank()) {
            CalendarInfoCard(
                title = calendarInfoTitle,
                description = calendarInfoMessage,
                x = sx(18f),
                y = sy(420f + calendarVerticalShift),
                baseWidth = sx(170f),
                maxWidth = sx(300f),
                height = sy(41f),
                backgroundDrawableId = calendarInfoPaper,
                zIndex = 1.03f,
            )
        }

        SceneButton(
            drawableId = calendarAddButton,
            contentDescription = "일정 추가",
            x = sx(325f),
            y = sy(420f + calendarVerticalShift),
            width = sx(39.4f),
            height = sy(41f),
            onClick = openAddDialog,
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
            color = Color(0xFFA36C3E),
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
private fun CalendarInfoCard(
    title: String,
    description: String,
    x: Dp,
    y: Dp,
    baseWidth: Dp,
    maxWidth: Dp,
    height: Dp,
    backgroundDrawableId: Int,
    zIndex: Float = 0f,
) {
    val textMeasurer = rememberTextMeasurer()
    val horizontalPadding = 16.dp
    val verticalPadding = 9.dp
    val baseFontSize = 21.sp
    val minFontSize = 13.sp
    val density = LocalDensity.current
    val infoTextStyle = MaterialTheme.typography.bodySmall.copy(
        fontFamily = AppBodyFamily,
        fontWeight = FontWeight.SemiBold,
    )
    val resolvedFontSize = remember(description, baseWidth, maxWidth) {
        var candidate = baseFontSize
        while (candidate.value >= minFontSize.value) {
            val measured = textMeasurer.measure(
                text = description,
                style = infoTextStyle.copy(fontSize = candidate),
                maxLines = 1,
                softWrap = false,
            )
            with(density) {
                if (measured.size.width.toDp() + horizontalPadding * 2 <= maxWidth) {
                    return@remember candidate
                }
            }
            candidate = (candidate.value - 1f).sp
        }
        minFontSize
    }
    val resolvedWidth = remember(description, resolvedFontSize, baseWidth, maxWidth) {
        val measured = textMeasurer.measure(
            text = description,
            style = infoTextStyle.copy(fontSize = resolvedFontSize),
            maxLines = 1,
            softWrap = false,
            constraints = Constraints(),
        )
        with(density) {
            (measured.size.width.toDp() + horizontalPadding * 2).coerceIn(baseWidth, maxWidth)
        }
    }

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(resolvedWidth)
            .height(height)
            .zIndex(zIndex),
    ) {
        Image(
            painter = painterResource(id = backgroundDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = description,
                color = Color(0xFF5F4730),
                style = infoTextStyle.copy(fontSize = resolvedFontSize),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun PaperTextButton(
    text: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    backgroundDrawableId: Int,
    onClick: () -> Unit,
    zIndex: Float = 0f,
) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .zIndex(zIndex)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = backgroundDrawableId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Text(
            text = text,
            color = Color(0xFFA36C3E),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.4.sp,
            ),
        )
    }
}

private fun anniversaryDescription(name: String): String {
    return when (name) {
        "신정" -> "새해의 시작을 기념하는 날입니다."
        "삼일절" -> "1919년 3.1 독립운동을 기리는 날입니다."
        "어린이날" -> "어린이의 행복과 존중을 기념하는 날입니다."
        "현충일" -> "순국선열과 호국영령을 추모하는 날입니다."
        "광복절" -> "광복을 기념하고 독립의 의미를 되새기는 날입니다."
        "개천절" -> "민족의 건국 이념을 기념하는 날입니다."
        "한글날" -> "한글 창제를 기념하는 날입니다."
        "크리스마스" -> "연말의 따뜻한 분위기를 나누는 기념일입니다."
        else -> "선택한 날짜의 기념일 정보입니다."
    }
}

private fun calendarInfoDescription(selectedDate: String, name: String): String {
    if (name.contains("대체공휴일")) {
        val baseName = name.removeSuffix(" 대체공휴일").ifBlank { selectedDate }
        return "${baseName}의 대체 공휴일입니다."
    }

    return when (name) {
        "신정" -> "새해의 시작을 기념하는 공휴일입니다."
        "설날", "설날 연휴" -> "가족과 함께 새해의 복을 기원하는 명절입니다."
        "삼일절" -> "1919년 3.1 독립운동을 기리는 국경일입니다."
        "어린이날" -> "어린이의 행복과 존중을 기념하는 날입니다."
        "부처님오신날" -> "부처님의 탄생을 기념하는 법정 공휴일입니다."
        "현충일" -> "순국선열과 호국영령을 추모하는 날입니다."
        "광복절" -> "광복을 기념하고 독립의 의미를 되새기는 국경일입니다."
        "개천절" -> "민족의 건국 이념을 기념하는 국경일입니다."
        "추석", "추석 연휴" -> "가족과 함께 풍요를 나누는 대표 명절입니다."
        "한글날" -> "한글 창제를 기념하는 국경일입니다."
        "크리스마스" -> "연말의 따뜻한 분위기를 나누는 기념일입니다."
        else -> "선택한 날짜의 기념일 또는 공휴일 안내입니다."
    }
}

private fun defaultCalendarInfoMessage(hasEvents: Boolean, hasDiaries: Boolean): String? {
    return when {
        !hasEvents && !hasDiaries -> "일정과 일기 모두 없습니다."
        !hasEvents && hasDiaries -> "일기만 있습니다."
        hasEvents && !hasDiaries -> "일기가 없습니다."
        else -> null
    }
}

private fun normalizedManualMessage(message: String?): String? {
    return when (message) {
        null -> null
        "지난 날의 일기는 작성하지 못합니다" -> "지난날의 일기는 작성할 수 없습니다"
        else -> message
    }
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
    boardHeaderRatio: Float,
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
        val availableWidth = this.maxWidth
        val availableHeight = this.maxHeight
        val headerHeight = availableHeight * boardHeaderRatio
        val gridBodyWidth = availableWidth
        val gridBodyHeight = availableHeight - headerHeight
        val rowWidth = gridBodyWidth
        val rowHeight = gridBodyHeight / weekCount
        val cellWidth = rowWidth / 7
        val cellHeight = rowHeight
        val density = LocalDensity.current
        val pawWidth = cellWidth * 0.52f
        val pawHeight = cellHeight * 0.55f
        val fontSize = with(density) { (cellHeight * 0.42f).toSp() }
        val dayNumberPaddingStart = 4.dp
        val dayNumberPaddingTop = 2.dp
        val pawPaddingEnd = 1.dp
        val pawPaddingBottom = 0.dp

        Column(
            modifier = Modifier
                .offset(y = headerHeight)
                .width(gridBodyWidth)
                .height(gridBodyHeight),
        ) {
            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier
                        .width(rowWidth)
                        .height(rowHeight)
                ) {
                    week.forEach { cellDate ->
                        val dateStr = cellDate.toString()
                        val inCurrentMonth = cellDate.month == month.month && cellDate.year == month.year
                        val isSelected = dateStr == selectedDate
                        val isToday = dateStr == today
                        val hasDiaryEntry = entryByDate[dateStr]
                            ?.any { !it.entryId.startsWith("device:") } == true
                        val isHoliday = dateStr in holidayDates
                        val numberColor = when {
                            !inCurrentMonth -> Color(0xFFD59F71)
                            isHoliday || cellDate.dayOfWeek == DayOfWeek.SUNDAY -> Color(0xFFD06A62)
                            cellDate.dayOfWeek == DayOfWeek.SATURDAY -> Color(0xFF6E9FD8)
                            else -> Color(0xFFA36C3E)
                        }

                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .height(cellHeight)
                                .clipToBounds()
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
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = dayNumberPaddingStart, top = dayNumberPaddingTop),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AppBodyFamily,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = fontSize,
                                    ),
                                )
                                if (hasDiaryEntry) {
                                    Image(
                                        painter = painterResource(id = pawStampDrawableId),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = pawPaddingEnd, bottom = pawPaddingBottom)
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
    onClick: () -> Unit,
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
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .offset(y = height * 0.07f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = timeText,
                color = Color(0xFF1E1A16),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize * 1.3f,
                ),
            )
            Text(
                text = titleText,
                modifier = Modifier
                    .padding(start = 24.dp)
                    .width(170.dp),
                color = Color(0xFF1E1A16),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize * 1.3f,
                ),
            )
        }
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

private fun resolveDrawableId(name: String, fallback: Int): Int {
    return when (name) {
        "calendar_back_button" -> R.drawable.calendar_back_button
        "calendar_wallpaper_background" -> R.drawable.calendar_wallpaper_background
        "calendar_background" -> R.drawable.image_15
        "calendar_grid_six_rows" -> R.drawable.image_17
        "calendar_grid_five_rows" -> R.drawable.image_16
        "calendar_nav_arrow" -> R.drawable.calendar_nav_arrow
        "paw_stamp" -> R.drawable.paw_stamp
        "diary_compose_button" -> R.drawable.calendar_diary_button
        "calendar_add_button" -> R.drawable.calendar_add_button
        "calendar_schedule_card" -> R.drawable.calendar_schedule_card
        "calendar_speech_bubble" -> R.drawable.calendar_speech_bubble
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
                events = listOf(
                    com.dailylog.data.remote.dto.CalendarEventRes(
                        eventId = "preview-event-1",
                        dateLocal = "2026-03-15",
                        title = "샘플 일정",
                        startTime = "14:00",
                        endTime = "15:00",
                        source = "manual",
                    )
                ),
            )
        ),
        onPrev = {},
        onNext = {},
        onDay = {},
        onViewEntry = {},
        onWriteDiary = {},
        onCreateEvent = {},
        onDeleteEvent = {},
        onUpdateEvent = { _, _ -> },
        onBack = {},
    )
}
