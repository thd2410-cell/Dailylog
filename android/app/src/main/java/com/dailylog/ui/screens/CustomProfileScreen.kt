package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CommonCodeRes
import com.dailylog.data.remote.dto.ProfileRes
import com.dailylog.ui.ProfileDashboardData
import com.dailylog.ui.ProfileFilterColors
import com.dailylog.ui.ProfileFilterKeys
import com.dailylog.ui.ProfileFilterLabels
import com.dailylog.ui.ProfileGraphPoint
import com.dailylog.ui.ProfileUiState
import com.dailylog.ui.components.AppBodyFamily
import kotlin.math.max
import java.time.LocalDate

@Composable
@Suppress("UNUSED_PARAMETER")
fun CustomProfileScreen(
    profileState: ProfileUiState,
    dashboard: ProfileDashboardData,
    updating: Boolean,
    onOpenEdit: () -> Unit,
    onLogout: () -> Unit,
    onToggleWeeklyFilter: (String) -> Unit,
    onToggleMonthlyFilter: (String) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onBack: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.wood_table_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 36.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.back_icon1),
                contentDescription = "뒤로가기",
                modifier = Modifier
                    .zIndex(3f)
                    .padding(start = 12.dp, top = 18.dp)
                    .size(72.dp)
                    .clickable(onClick = onBack),
            )
            Box(
                modifier = Modifier
                    .zIndex(3f)
                    .align(Alignment.TopEnd)
                    .padding(top = 28.dp, end = 20.dp)
                    .background(
                        color = Color(0xFFF6D8D6),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .border(
                        width = 2.dp,
                        color = Color(0xFFC0565A),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .clickable(onClick = onLogout)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "로그아웃",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = Color(0xFF7A1F24),
                )
            }
            when (profileState) {
                is ProfileUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFE5B84F))
                }
                is ProfileUiState.Error -> ProfileErrorContent(
                    message = profileState.msg,
                )
                is ProfileUiState.Ready -> ProfileContent(
                    profile = profileState.profile,
                    dashboard = dashboard,
                    onOpenEdit = onOpenEdit,
                    onToggleWeeklyFilter = onToggleWeeklyFilter,
                    onToggleMonthlyFilter = onToggleMonthlyFilter,
                    onPrevWeek = onPrevWeek,
                    onNextWeek = onNextWeek,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onBack = onBack,
                )
            }
        }
    }
}

@Composable
private fun ProfileErrorContent(
    message: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProfileContent(
    profile: ProfileRes,
    dashboard: ProfileDashboardData,
    onOpenEdit: () -> Unit,
    onToggleWeeklyFilter: (String) -> Unit,
    onToggleMonthlyFilter: (String) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Spacer(Modifier.height(82.dp)) }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .aspectRatio(600f / 155f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.calendar_schedule_card),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp, end = 18.dp, top = 24.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = profileEmotionDrawableFor(dashboard.representativeEmotion)),
                        contentDescription = "대표 감정",
                        modifier = Modifier
                            .size(60.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${dashboard.streakDays}일 연속 작성",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppBodyFamily,
                            ),
                            color = Color(0xFF312011),
                        )
                        Text(
                            text = profile.nickname.ifBlank { profile.username },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = AppBodyFamily,
                            ),
                            color = Color(0xFF1F1209),
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.profile_settings_reference),
                        contentDescription = "개인정보 수정",
                        modifier = Modifier
                            .size(42.dp)
                            .clickable { onOpenEdit() },
                    )
                }
            }
        }
        item {
            GraphCard(
                title = dashboard.weeklyTitle,
                selectedFilters = dashboard.weeklyFilters,
                points = dashboard.weeklyPoints,
                isLineChart = false,
                onPrev = onPrevWeek,
                onNext = onNextWeek,
                onToggleFilter = onToggleWeeklyFilter,
            )
        }
        item {
            GraphCard(
                title = dashboard.monthlyTitle,
                selectedFilters = dashboard.monthlyFilters,
                points = dashboard.monthlyPoints,
                isLineChart = true,
                onPrev = onPrevMonth,
                onNext = onNextMonth,
                onToggleFilter = onToggleMonthlyFilter,
            )
        }
    }
}

@Composable
private fun GraphCard(
    title: String,
    selectedFilters: List<String>,
    points: List<ProfileGraphPoint>,
    isLineChart: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleFilter: (String) -> Unit,
) {
    var filterExpanded by remember { mutableStateOf(false) }
    var showMinFilterPopup by remember { mutableStateOf(false) }
    val showMinFilterRequiredPopup = { showMinFilterPopup = true }
    val dismissMinFilterRequiredPopup = { showMinFilterPopup = false }

    fun tryToggleFilter(key: String) {
        if (key in selectedFilters && selectedFilters.size == 1) {
            showMinFilterRequiredPopup()
            return
        }
        onToggleFilter(key)
    }

    if (showMinFilterPopup) {
        MinFilterRequiredDialog(
            onDismiss = dismissMinFilterRequiredPopup,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .aspectRatio(593f / 425f),
    ) {
        Image(
            painter = painterResource(id = R.drawable.calendar_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-10).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.calendar_nav_arrow),
                        contentDescription = "이전",
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer { rotationZ = 0f }
                            .clickable(onClick = onPrev),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = title,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppBodyFamily,
                        ),
                        color = Color(0xFF3C2B18),
                    )
                    Spacer(Modifier.width(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.calendar_nav_arrow),
                        contentDescription = "다음",
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer { rotationZ = 180f }
                            .clickable(onClick = onNext),
                    )
                }
                Box(
                    modifier = Modifier.align(Alignment.CenterEnd),
                ) {
                    FilterChip(
                        selected = selectedFilters.isNotEmpty(),
                        onClick = { filterExpanded = true },
                        modifier = Modifier.offset(y = (-5).dp),
                        label = {
                            Text(
                                "필터 ${selectedFilters.size}/3",
                                fontFamily = AppBodyFamily,
                            )
                        },
                        trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0xFFFFF1C4),
                            selectedContainerColor = Color(0xFFFFE17A),
                        ),
                    )
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        ProfileFilterKeys.forEach { key ->
                            val isSelected = key in selectedFilters
                            DropdownMenuItem(
                                text = { Text(ProfileFilterLabels[key] ?: key, fontFamily = AppBodyFamily) },
                                onClick = { tryToggleFilter(key) },
                                trailingIcon = {
                                    if (isSelected) {
                                        Icon(Icons.Filled.Check, contentDescription = null)
                                    }
                                },
                            )
                        }
                    }
                }
            }
            SelectedFilters(
                selectedFilters = selectedFilters,
                onToggleFilter = ::tryToggleFilter,
            )
            Spacer(Modifier.height(6.dp))
            if (isLineChart) {
                MonthlyLineChart(points = points, selectedFilters = selectedFilters)
            } else {
                WeeklyBarChart(points = points, selectedFilters = selectedFilters)
            }
        }
    }
}

@Composable
private fun SelectedFilters(
    selectedFilters: List<String>,
    onToggleFilter: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        selectedFilters.forEach { key ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = chartColor(key).copy(alpha = 0.18f),
                modifier = Modifier.clickable { onToggleFilter(key) },
            ) {
                Text(
                    text = ProfileFilterLabels[key] ?: key,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AppBodyFamily),
                    color = Color(0xFF5B431A),
                )
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(points: List<ProfileGraphPoint>, selectedFilters: List<String>) {
    val filters = selectedFilters.ifEmpty { listOf("happy") }
    val maxValue = max(0.2f, points.flatMap { point -> filters.map { key -> point.values[key] ?: 0f } }.maxOrNull() ?: 0f)

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp)
        ) {
            val leftPad = 10.dp.toPx()
            val rightPad = 10.dp.toPx()
            val topPad = 10.dp.toPx()
            val bottomPad = 22.dp.toPx()
            val chartHeight = size.height - topPad - bottomPad
            val chartWidth = size.width - leftPad - rightPad
            val groupWidth = chartWidth / points.size.coerceAtLeast(1)
            val barSlot = groupWidth / (filters.size + 1)

            for (i in 0..3) {
                val y = topPad + chartHeight * (i / 3f)
                drawLine(Color(0xFFF0E2BE), Offset(leftPad, y), Offset(leftPad + chartWidth, y), 1.dp.toPx())
            }

            points.forEachIndexed { index, point ->
                val baseX = leftPad + groupWidth * index
                filters.forEachIndexed { filterIndex, key ->
                    val ratio = ((point.values[key] ?: 0f) / maxValue).coerceIn(0f, 1f)
                    val barHeight = chartHeight * ratio
                    val x = baseX + barSlot * (filterIndex + 0.5f)
                    drawRoundRect(
                        color = chartColor(key),
                        topLeft = Offset(x, topPad + chartHeight - barHeight),
                        size = Size(barSlot * 0.72f, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .padding(top = 4.dp, bottom = 8.dp)
        ) {
            points.forEach { point ->
                Text(
                    text = when (point.date.dayOfWeek.value % 7) {
                        0 -> "일"
                        1 -> "월"
                        2 -> "화"
                        3 -> "수"
                        4 -> "목"
                        5 -> "금"
                        else -> "토"
                    },
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AppBodyFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF7B6543),
                )
            }
        }
    }
}

@Composable
private fun MonthlyLineChart(points: List<ProfileGraphPoint>, selectedFilters: List<String>) {
    val filters = selectedFilters.ifEmpty { listOf("happy") }
    val maxValue = max(0.2f, points.flatMap { point -> filters.map { key -> point.values[key] ?: 0f } }.maxOrNull() ?: 0f)
    val labelDays = remember(points) {
        val monthLength = points.lastOrNull()?.date?.lengthOfMonth() ?: 0
        val targets = listOf(1, 5, 10, 15, 20, 25) + listOfNotNull(if (monthLength >= 30) 30 else null)
        points.filter { it.date.dayOfMonth in targets }
    }

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp)
        ) {
            val leftPad = 10.dp.toPx()
            val rightPad = 10.dp.toPx()
            val topPad = 10.dp.toPx()
            val bottomPad = 14.dp.toPx()
            val chartHeight = size.height - topPad - bottomPad
            val chartWidth = size.width - leftPad - rightPad
            val stepX = if (points.size > 1) chartWidth / (points.size - 1) else chartWidth

            for (i in 0..3) {
                val y = topPad + chartHeight * (i / 3f)
                drawLine(Color(0xFFF0E2BE), Offset(leftPad, y), Offset(leftPad + chartWidth, y), 1.dp.toPx())
            }

            filters.forEach { key ->
                val path = Path()
                points.forEachIndexed { index, point ->
                    val ratio = ((point.values[key] ?: 0f) / maxValue).coerceIn(0f, 1f)
                    val x = leftPad + stepX * index
                    val y = topPad + chartHeight * (1f - ratio)
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = chartColor(key), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                points.forEachIndexed { index, point ->
                    val ratio = ((point.values[key] ?: 0f) / maxValue).coerceIn(0f, 1f)
                    drawCircle(
                        color = chartColor(key),
                        radius = 4.dp.toPx(),
                        center = Offset(leftPad + stepX * index, topPad + chartHeight * (1f - ratio)),
                    )
                }
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp)
        ) {
            val availableWidth = this.maxWidth
            val leftPad = 10.dp
            val rightPad = 10.dp
            val chartWidth = availableWidth - leftPad - rightPad
            labelDays.forEach { labelPoint ->
                val index = points.indexOfFirst { it.date == labelPoint.date }.coerceAtLeast(0)
                val fraction = if (points.size <= 1) 0f else index.toFloat() / (points.size - 1).toFloat()
                Text(
                    text = "${labelPoint.date.dayOfMonth}",
                    modifier = Modifier
                        .width(28.dp)
                        .offset(x = leftPad + (chartWidth * fraction) - 14.dp)
                        .padding(top = 2.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AppBodyFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF7B6543),
                )
            }
        }
    }
}

@Composable
private fun MinFilterRequiredDialog(
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(593f / 425f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 36.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "필터는 최소 1개 필요해요.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF4A3418),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Button(onClick = onDismiss) {
                    Text("확인", fontFamily = AppBodyFamily)
                }
            }
        }
    }
}

private fun resolveProfileDrawableId(
    name: String,
    fallback: Int,
): Int {
    return when (name) {
        "emotion_happy" -> R.drawable.emotion_happy
        "emotion_surprised" -> R.drawable.emotion_surprised
        "emotion_angry" -> R.drawable.emotion_angry
        "emotion_sad" -> R.drawable.emotion_sad
        "emotion_disgust" -> R.drawable.emotion_disgust
        "emotion_fearful" -> R.drawable.emotion_fearful
        else -> fallback
    }
}

private fun profileEmotionDrawableFor(
    emotion: String,
): Int = when (emotion) {
    "happy", "happiness", "joy", "achievement", "ease", "stability", "energy", "connection" ->
        resolveProfileDrawableId("emotion_happy", R.drawable.emotion_happy)
    "surprised", "surprise" ->
        resolveProfileDrawableId("emotion_surprised", R.drawable.emotion_surprised)
    "angry", "anger" ->
        resolveProfileDrawableId("emotion_angry", R.drawable.emotion_angry)
    "sad", "sadness" ->
        resolveProfileDrawableId("emotion_sad", R.drawable.emotion_sad)
    "disgust" ->
        resolveProfileDrawableId("emotion_disgust", R.drawable.emotion_disgust)
    "fearful", "fear" ->
        resolveProfileDrawableId("emotion_fearful", R.drawable.emotion_fearful)
    else ->
        resolveProfileDrawableId("emotion_happy", R.drawable.emotion_happy)
}

private fun chartColor(key: String): Color = Color(ProfileFilterColors[key] ?: 0xFFD5B16C)

private val PreviewProfile = ProfileRes(
    userId = "user-1",
    email = "preview@example.com",
    username = "preview_user",
    nickname = "김싸피",
    gender = "여성",
    birthDate = "2000-01-01",
    job = "대학생",
    region = "서울",
    createdAt = "2026-03-17T09:00:00",
    purposes = listOf(CommonCodeRes(codeId = "steady", codeName = "꾸준히 일기 써보기")),
    interests = listOf(
        CommonCodeRes(codeId = "book", codeName = "독서"),
        CommonCodeRes(codeId = "walk", codeName = "산책"),
    ),
)

private val PreviewDashboard = ProfileDashboardData(
    representativeEmotion = "happy",
    streakDays = 7,
    weeklyTitle = "3월 3주차",
    monthlyTitle = "2026년 3월",
    weeklyPoints = listOf(
        ProfileGraphPoint(LocalDate.of(2026, 3, 16), mapOf("happy" to 0.7f, "joy" to 0.6f, "ease" to 0.5f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 17), mapOf("happy" to 0.5f, "joy" to 0.4f, "ease" to 0.6f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 18), mapOf("happy" to 0.9f, "joy" to 0.8f, "ease" to 0.4f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 19), mapOf("happy" to 0.4f, "joy" to 0.5f, "ease" to 0.7f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 20), mapOf("happy" to 0.8f, "joy" to 0.7f, "ease" to 0.6f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 21), mapOf("happy" to 0.6f, "joy" to 0.5f, "ease" to 0.8f)),
        ProfileGraphPoint(LocalDate.of(2026, 3, 22), mapOf("happy" to 0.85f, "joy" to 0.75f, "ease" to 0.65f)),
    ),
    monthlyPoints = (1..31).map { day ->
        val wave = ((day % 7) + 2) / 10f
        ProfileGraphPoint(
            LocalDate.of(2026, 3, day),
            mapOf(
                "happy" to wave.coerceIn(0.2f, 1f),
                "joy" to (wave + 0.1f).coerceIn(0.2f, 1f),
                "ease" to (0.9f - wave / 2f).coerceIn(0.2f, 1f),
            )
        )
    },
    weeklyFilters = listOf("happy", "joy", "ease"),
    monthlyFilters = listOf("happy", "joy", "ease"),
)

@Preview(name = "Custom Profile (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Custom Profile (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Custom Profile (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CustomProfileScreenPreview() {
    CustomProfileScreen(
        profileState = ProfileUiState.Ready(PreviewProfile),
        dashboard = PreviewDashboard,
        updating = false,
        onOpenEdit = {},
        onLogout = {},
        onToggleWeeklyFilter = {},
        onToggleMonthlyFilter = {},
        onPrevWeek = {},
        onNextWeek = {},
        onPrevMonth = {},
        onNextMonth = {},
        onBack = {},
    )
}
