package com.dailylog.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.components.AppBodyFamily
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private const val figmaHomeCanvasWidth = 390f
private const val figmaHomeCanvasHeight = 844f
private const val homeCalendarBackgroundAspectRatio = 560f / 521f
private const val homeCalendarBoardWidthRatio = 528f / 560f
private const val homeCalendarBoardFiveRowsAspectRatio = 528f / 423f
private const val homeCalendarBoardSixRowsAspectRatio = 528f / 422f
private const val homeCalendarBoardFiveRowsHeaderRatio = 34f / 423f
private const val homeCalendarBoardSixRowsHeaderRatio = 34f / 422f
private val homeCalendarBoardOffsetX = 0.dp
private val homeCalendarBoardOffsetY = 0.dp
private val homeCalendarBoardWidthAdjust = 0.dp
private val homeCalendarBoardHeightAdjust = 0.dp
private val homeCalendarGridOffsetX = 0.dp
private val homeCalendarGridOffsetY = 0.dp

@Composable
fun MainRoomHomeScreen(
    todayEntry: DiaryEntryRes?,
    calendarMonth: YearMonth,
    calendarEntries: List<CalendarItem>,
    holidayDates: Set<String>,
    onViewProfile: () -> Unit,
    onViewTutorial: () -> Unit,
    onOpenTempPage: () -> Unit,
    onOpenRecommendationRating: () -> Unit,
    onStartCheckIn: () -> Unit,
    onViewDiary: () -> Unit,
    onPrevCalendarMonth: () -> Unit,
    onNextCalendarMonth: () -> Unit,
    onViewCalendar: () -> Unit,
) {
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var hintTriggerCount by rememberSaveable { mutableStateOf(0) }
    var isHintActive by remember { mutableStateOf(false) }
    val hasTodayEntry = remember(todayEntry) {
        todayEntry?.createdAt?.startsWith(LocalDate.now().toString()) == true
    }

    fun triggerInteractionHint() {
        hintTriggerCount += 1
    }

    LaunchedEffect(hintTriggerCount) {
        if (hintTriggerCount == 0) return@LaunchedEffect
        isHintActive = true
        val currentTrigger = hintTriggerCount
        kotlinx.coroutines.delay(5_000)
        if (currentTrigger == hintTriggerCount) {
            isHintActive = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        val availableWidth = this.maxWidth
        val availableHeight = this.maxHeight
        val todayLabel = remember { LocalDate.now().toString().replace('-', '.') }
        fun sx(px: Float): Dp = (availableWidth.value * (px / figmaHomeCanvasWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / figmaHomeCanvasHeight)).dp

        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::triggerInteractionHint,
                ),
        )

        Column(
            modifier = Modifier
                .offset(x = sx(20f), y = sy(36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::triggerInteractionHint,
                )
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
                text = todayLabel,
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 21.12.sp,
                ),
            )
        }

        Column(
            modifier = Modifier
                .offset(x = sx(182f), y = sy(40f))
                .width(sx(178f))
                .zIndex(3f),
            horizontalAlignment = Alignment.End,
        ) {
            SceneObject(
                drawableId = R.drawable.paw_button,
                contentDescription = "메뉴 열기",
                x = 0.dp,
                y = 0.dp,
                width = sx(55f),
                height = sy(55f),
                highlighted = isHintActive,
                onClick = { isMenuExpanded = !isMenuExpanded },
            )

            if (isMenuExpanded) {
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "프로필",
                    iconId = R.drawable.profile_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onViewProfile,
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "튜토리얼",
                    iconId = R.drawable.tutorial_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onViewTutorial,
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "임시페이지",
                    iconId = R.drawable.tutorial_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onOpenTempPage,
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "추천",
                    iconId = R.drawable.diary_view_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = {
                        isMenuExpanded = false
                        onOpenRecommendationRating()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "일기 작성",
                    iconId = R.drawable.diary_write_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onStartCheckIn,
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "일기장",
                    iconId = R.drawable.diary_view_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onViewDiary,
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "캘린더",
                    iconId = R.drawable.calendar_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    highlighted = isHintActive,
                    onClick = onViewCalendar,
                )
            }
        }

        MainWallCalendar(
            month = calendarMonth,
            entries = calendarEntries,
            holidayDates = holidayDates,
            x = availableWidth * 0.0725f,
            y = sy(112f),
            width = availableWidth * 0.855f,
            onPrevMonth = onPrevCalendarMonth,
            onNextMonth = onNextCalendarMonth,
            onClick = onViewCalendar,
            highlighted = isHintActive,
            zIndex = 0.2f,
        )

        Image(
            painter = painterResource(id = R.drawable.rug),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = -sy(30f))
                .width(sx(437.95f))
                .height(sy(162f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::triggerInteractionHint,
                ),
        )

        SceneObject(
            drawableId = R.drawable.flowerpot,
            contentDescription = null,
            x = sx(319f),
            y = sy(548f),
            width = sx(67.5f),
            height = sy(99f),
            onClick = ::triggerInteractionHint,
        )

        SceneObject(
            drawableId = R.drawable.cat,
            contentDescription = "고양이와 대화하기",
            x = sx(15.6f),
            y = sy(420f),
            width = sx(216.70f),
            height = sy(319.88f),
            highlighted = isHintActive,
            onClick = onStartCheckIn,
            zIndex = 0.5f,
        )

        SceneObject(
            drawableId = R.drawable.wood_table,
            contentDescription = null,
            x = sx(134.4f),
            y = sy(620f),
            width = sx(233.24f),
            height = sy(131.67f),
            onClick = ::triggerInteractionHint,
            zIndex = 0.8f,
        )

        SceneObject(
            drawableId = R.drawable.diary,
            contentDescription = "일기 확인",
            x = sx(169.4f),
            y = sy(620f),
            width = sx(174.8f),
            height = sy(83.03f),
            highlighted = isHintActive,
            onClick = onViewDiary,
            zIndex = 1.1f,
        )
    }
}

@Composable
fun MainWallCalendar(
    month: YearMonth,
    entries: List<CalendarItem>,
    holidayDates: Set<String>,
    x: Dp,
    y: Dp,
    width: Dp,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    zIndex: Float = 0f,
) {
    val today = LocalDate.now().toString()
    val calendarBackground = resolveHomeDrawableId("image_15", R.drawable.wall_calendar)
    val calendarBoardFiveRows = resolveHomeDrawableId("image_16", R.drawable.wall_calendar)
    val calendarBoardSixRows = resolveHomeDrawableId("image_17", R.drawable.wall_calendar)
    val entryByDate = remember(entries) { entries.groupBy { it.date } }
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val weekCount = maxOf(5, ((firstDayOffset + month.lengthOfMonth()) + 6) / 7)
    val boardAspectRatio =
        if (weekCount <= 5) homeCalendarBoardFiveRowsAspectRatio else homeCalendarBoardSixRowsAspectRatio
    val boardHeaderRatio =
        if (weekCount <= 5) homeCalendarBoardFiveRowsHeaderRatio else homeCalendarBoardSixRowsHeaderRatio
    val height = width / homeCalendarBackgroundAspectRatio
    val boardBaseWidth = width * homeCalendarBoardWidthRatio
    val boardWidth = boardBaseWidth + homeCalendarBoardWidthAdjust
    val boardBaseHeight = boardWidth / boardAspectRatio
    val boardHeight = boardBaseHeight + homeCalendarBoardHeightAdjust
    val boardX = (width - boardWidth) / 2 + homeCalendarBoardOffsetX
    val boardY = height * 0.16f + homeCalendarBoardOffsetY

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .pulseHint(highlighted)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .zIndex(zIndex),
    ) {
        Image(
            painter = painterResource(id = calendarBackground),
            contentDescription = "캘린더로 이동",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = "${month.year}년 ${month.monthValue.toString().padStart(2, '0')}월",
            color = Color(0xFFA36C3E),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
            ),
            modifier = Modifier
                .offset(x = width * 0.19f, y = height * 0.045f + 5.dp)
                .width(width * 0.62f),
        )

        Image(
            painter = painterResource(id = R.drawable.diary_left_arrow),
            contentDescription = "이전 달",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = width * 0.18f, y = height * 0.045f + 5.dp)
                .width(width * 0.08f)
                .height(height * 0.06f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPrevMonth,
                )
                .zIndex(2f),
        )

        Image(
            painter = painterResource(id = R.drawable.diary_nav_arrow),
            contentDescription = "다음 달",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = width * 0.74f, y = height * 0.045f + 5.dp)
                .width(width * 0.08f)
                .height(height * 0.06f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNextMonth,
                )
                .zIndex(2f),
        )

        HomeCalendarGrid(
            month = month,
            today = today,
            entryByDate = entryByDate,
            holidayDates = holidayDates,
            weekCount = weekCount,
            boardHeaderRatio = boardHeaderRatio,
            drawHighlight = true,
            drawContent = false,
            modifier = Modifier
                .offset(x = boardX + homeCalendarGridOffsetX, y = boardY + homeCalendarGridOffsetY)
                .width(boardWidth)
                .height(boardHeight)
                .zIndex(0.5f),
        )

        Image(
            painter = painterResource(id = if (weekCount <= 5) calendarBoardFiveRows else calendarBoardSixRows),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = boardX, y = boardY)
                .width(boardWidth)
                .height(boardHeight)
                .zIndex(1f),
        )

        HomeCalendarGrid(
            month = month,
            today = today,
            entryByDate = entryByDate,
            holidayDates = holidayDates,
            weekCount = weekCount,
            boardHeaderRatio = boardHeaderRatio,
            drawHighlight = false,
            drawContent = true,
            modifier = Modifier
                .offset(x = boardX + homeCalendarGridOffsetX, y = boardY + homeCalendarGridOffsetY)
                .width(boardWidth)
                .height(boardHeight)
                .zIndex(2f),
        )
    }
}

@Composable
private fun HomeCalendarGrid(
    month: YearMonth,
    today: String,
    entryByDate: Map<String, List<CalendarItem>>,
    holidayDates: Set<String>,
    weekCount: Int,
    boardHeaderRatio: Float,
    drawHighlight: Boolean,
    drawContent: Boolean,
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
        val gridBodyWidth = availableWidth
        val gridBodyHeight = availableHeight - headerHeight
        val rowWidth = gridBodyWidth
        val rowHeight = gridBodyHeight / weekCount
        val cellWidth = rowWidth / 7
        val cellHeight = rowHeight
        val density = LocalDensity.current
        val fontSize = with(density) { (cellHeight * 0.42f).toSp() }
        val dayNumberPaddingStart = 4.dp
        val dayNumberPaddingTop = 2.dp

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
                        val isToday = dateStr == today
                        val hasEntry = entryByDate[dateStr]?.isNotEmpty() == true
                        val isHoliday = dateStr in holidayDates
                        val numberColor = when {
                            !inCurrentMonth -> Color(0xFFBFAF9B)
                            isHoliday || cellDate.dayOfWeek == DayOfWeek.SUNDAY -> Color(0xFFD06A62)
                            cellDate.dayOfWeek == DayOfWeek.SATURDAY -> Color(0xFF6E9FD8)
                            else -> Color(0xFFA36C3E)
                        }

                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .height(cellHeight),
                        ) {
                            if (drawHighlight && isToday) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawBehind {
                                            val todayHighlightOffsetPx = 2f
                                            drawRect(
                                                color = Color(0xFFF7E5C3),
                                                topLeft = Offset(0f, todayHighlightOffsetPx),
                                                size = Size(size.width, size.height - todayHighlightOffsetPx),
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
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeMenuButton(
    label: String,
    iconId: Int,
    width: Dp,
    height: Dp,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .pulseHint(highlighted)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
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
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = Color(0xFF8D5B23),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.56f,
                ),
            )
        }
    }
}

@Composable
private fun SceneObject(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    zIndex: Float = 0f,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(zIndex)
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .pulseHint(highlighted)
            .then(clickableModifier),
    )
}

@Composable
private fun Modifier.pulseHint(active: Boolean): Modifier {
    val transition = rememberInfiniteTransition(label = "home_hint_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 0.952f,
        targetValue = 1.064f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "home_hint_scale",
    )

    return if (active) {
        this.graphicsLayer {
            scaleX = pulseScale
            scaleY = pulseScale
        }
    } else {
        this
    }
}

@Composable
private fun resolveHomeDrawableId(name: String, fallback: Int): Int {
    val context = LocalContext.current
    val resolved = remember(context, name) {
        context.resources.getIdentifier(name, "drawable", context.packageName)
    }
    return if (resolved != 0) resolved else fallback
}
