package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.DiaryEditReq
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.DiaryEditDialog
import com.dailylog.ui.DiaryEditState
import com.dailylog.ui.components.AppBodyFamily
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val customDiaryWidth = 390f
private const val customDiaryHeight = 845f
private val customDiaryMetricOrder = listOf("stability", "achievement", "energy", "connection", "joy", "ease")
private val customDiaryMetricTitleMap = mapOf(
    "stability" to "Stability",
    "achievement" to "Achievement",
    "energy" to "Energy",
    "connection" to "Connection",
    "joy" to "Joy",
    "ease" to "Ease",
)
private val customDiaryMetricKoMap = mapOf(
    "stability" to "안정감",
    "achievement" to "성취감",
    "energy" to "활력",
    "connection" to "유대감",
    "joy" to "즐거움",
    "ease" to "여유",
)

private data class CustomCurvedGlyph(
    val text: String,
    val x: Float,
    val curveOffsetY: Float,
    val width: Float,
)

private data class CustomCurvedLine(
    val glyphs: List<CustomCurvedGlyph>,
)

private fun buildCustomCurvedLines(
    text: String,
    measurer: androidx.compose.ui.text.TextMeasurer,
    style: TextStyle,
    maxWidthPx: Float,
    curveHeightPx: Float,
): List<CustomCurvedLine> {
    if (maxWidthPx <= 0f) return emptyList()

    val lines = mutableListOf<CustomCurvedLine>()
    val currentGlyphs = mutableListOf<Pair<AnnotatedString, Float>>()
    var currentWidth = 0f

    fun flushLine() {
        var runningX = 0f
        val glyphs = currentGlyphs.map { (annotated, glyphWidth) ->
            val centerX = runningX + (glyphWidth / 2f)
            val normalized = ((centerX / maxWidthPx) - 0.5f) * 2f
            val curve = -curveHeightPx * (1f - (normalized * normalized)).coerceAtLeast(0f)
            CustomCurvedGlyph(
                text = annotated.text,
                x = runningX,
                curveOffsetY = curve,
                width = glyphWidth,
            ).also { runningX += glyphWidth }
        }
        lines += CustomCurvedLine(glyphs)
        currentGlyphs.clear()
        currentWidth = 0f
    }

    text.forEach { char ->
        if (char == '\n') {
            flushLine()
            return@forEach
        }

        val annotated = AnnotatedString(char.toString())
        val glyphWidth = measurer.measure(text = annotated, style = style).size.width.toFloat()

        if (currentWidth + glyphWidth > maxWidthPx && currentGlyphs.isNotEmpty()) {
            flushLine()
        }

        currentGlyphs += annotated to glyphWidth
        currentWidth += glyphWidth
    }

    if (currentGlyphs.isNotEmpty() || lines.isEmpty()) flushLine()
    return lines
}

@Composable
fun CustomDiaryScreen(
    entry: DiaryEntryRes,
    onBack: () -> Unit,
    onAddSchedule: () -> Unit,
    onEdit: (DiaryEditReq) -> Unit,
    onArchive: () -> Unit,
    diaryEditState: DiaryEditState,
) {
    val context = LocalContext.current
    var isMoreExpanded by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showArchiveConfirm by remember { mutableStateOf(false) }
    var showGraphPopup by remember { mutableStateOf(false) }

    val background = R.drawable.wood_table_background
    val book = remember {
        resolveCustomDiaryDrawableId(context, "diary_book_open", R.drawable.signup1_page_sheet)
    }
    val moreButton = remember {
        resolveCustomDiaryDrawableId(context, "diary_more_collapsed_button", R.drawable.checkedbrownbox)
    }
    val editButton = remember {
        resolveCustomDiaryDrawableId(context, "diary_edit_button", moreButton)
    }
    val saveButton = remember {
        resolveCustomDiaryDrawableId(context, "diary_save_button", moreButton)
    }
    val shareButton = remember {
        resolveCustomDiaryDrawableId(context, "diary_share_button", moreButton)
    }
    val leftNavArrow = remember {
        resolveCustomDiaryDrawableId(context, "diary_left_arrow", R.drawable.back_icon1)
    }
    val navArrow = remember {
        resolveCustomDiaryDrawableId(context, "diary_nav_arrow", R.drawable.arrow_down_button)
    }
    val graphButton = remember {
        resolveCustomDiaryDrawableId(context, "diary_graph_button", R.drawable.profile_menu_icon)
    }
    val addButton = remember {
        resolveCustomDiaryDrawableId(context, "calendar_add_button", R.drawable.profile_menu_icon)
    }
    val scheduleCard = remember {
        resolveCustomDiaryDrawableId(context, "calendar_schedule_card", R.drawable.wood_table_background)
    }
    val graphPopupPaper = R.drawable.login_background2
    val graphFrame = remember {
        resolveCustomDiaryDrawableId(context, "hexagon_chart_frame", R.drawable.profile_menu_icon)
    }

    if (diaryEditState is DiaryEditState.Success) {
        showEditDialog = false
    }

    if (showEditDialog) {
        DiaryEditDialog(
            entry = entry,
            onSave = onEdit,
            onDismiss = { showEditDialog = false },
        )
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("일기 보관", fontFamily = AppBodyFamily) },
            text = { Text("이 일기를 보관함으로 이동할까요?", fontFamily = AppBodyFamily) },
            confirmButton = {
                TextButton(onClick = {
                    showArchiveConfirm = false
                    onArchive()
                }) {
                    Text("보관", fontFamily = AppBodyFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveConfirm = false }) {
                    Text("취소", fontFamily = AppBodyFamily)
                }
            },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / customDiaryWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / customDiaryHeight)).dp

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Image(
            painter = painterResource(id = R.drawable.back_icon1),
            contentDescription = "뒤로가기",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(14f), y = sy(10f))
                .width(sx(60f))
                .height(sy(60f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack,
                ),
        )

        if (isMoreExpanded == 1) {
            CustomDiaryIconButton(
                drawableId = editButton,
                contentDescription = "편집",
                x = sx(257f),
                y = sy(56f),
                width = sx(94f),
                height = sy(42f),
                zIndex = 3f,
                onClick = { showEditDialog = true },
            )
            CustomDiaryIconButton(
                drawableId = saveButton,
                contentDescription = "보관",
                x = sx(257f),
                y = sy(102f),
                width = sx(94f),
                height = sy(42f),
                zIndex = 3f,
                onClick = { showArchiveConfirm = true },
            )
            CustomDiaryIconButton(
                drawableId = shareButton,
                contentDescription = "그래프",
                x = sx(257f),
                y = sy(148f),
                width = sx(94f),
                height = sy(42f),
                zIndex = 3f,
                onClick = { showGraphPopup = true },
            )
        }

        CustomDiaryIconButton(
            drawableId = moreButton,
            contentDescription = "더보기",
            x = sx(257f),
            y = sy(12f),
            width = sx(94f),
            height = sy(38f),
            zIndex = 3f,
            onClick = { isMoreExpanded = if (isMoreExpanded == 0) 1 else 0 },
        )

        Image(
            painter = painterResource(id = book),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(10f), y = sy(72f))
                .width(sx(412f))
                .height(sy(465f)),
        )

        Row(
            modifier = Modifier
                .offset(x = sx(96f), y = sy(106f))
                .width(sx(182f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CustomDiaryArrowButton(
                drawableId = leftNavArrow,
                rotateDegrees = 0f,
                width = sx(18f),
                height = sy(18f),
                onClick = {},
            )
            Text(
                text = runCatching {
                    LocalDate.parse(entry.createdAt.take(10))
                        .format(DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN))
                }.getOrDefault(entry.createdAt.take(10)),
                color = Color(0xFF7A5540),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
            )
            CustomDiaryArrowButton(
                drawableId = navArrow,
                rotateDegrees = 0f,
                width = sx(18f),
                height = sy(18f),
                onClick = {},
            )
        }

        Image(
            painter = painterResource(id = emotionDrawableFor(entry.dominantEmotion, context)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(298f), y = sy(98f))
                .width(sx(52f))
                .height(sy(52f)),
        )

        CustomDiaryLinedContent(
            text = entry.content,
            x = sx(57f),
            y = sy(154f),
            width = sx(273.6f),
            height = sy(300f),
        )

        val scheduleTitles = remember(entry) {
            when {
                entry.highlights.isNotEmpty() -> entry.highlights.take(2)
                entry.tags.isNotEmpty() -> entry.tags.take(2).map { "#$it" }
                else -> listOf("일정 제목", "일정 제목")
            }
        }

        scheduleTitles.forEachIndexed { index, title ->
            DiaryScheduleCard(
                backgroundDrawableId = scheduleCard,
                timeText = "00:00",
                titleText = title,
                x = sx(28f),
                y = sy(536f + (index * 95f)),
                width = sx(334f),
                height = sy(74f),
            )
        }

        CustomDiaryIconButton(
            drawableId = graphButton,
            contentDescription = "그래프",
            x = sx(110f),
            y = sy(724f),
            width = sx(72f),
            height = sy(72f),
            onClick = { showGraphPopup = true },
        )

        CustomDiaryIconButton(
            drawableId = addButton,
            contentDescription = "추가",
            x = sx(236f),
            y = sy(724f),
            width = sx(72f),
            height = sy(72f),
            onClick = onAddSchedule,
        )

        if (showGraphPopup) {
            CustomDiaryGraphPopup(
                emotionIcon = emotionDrawableFor(entry.dominantEmotion, context),
                paperDrawableId = graphPopupPaper,
                graphFrameDrawableId = graphFrame,
                metrics = entry.wellnessMetrics,
                recommendation = entry.tomorrowAction["text"]?.toString()
                    ?: entry.tomorrowAction["todo"]?.toString()
                    ?: "추천 할 일이 아직 없어요.",
                sx = ::sx,
                sy = ::sy,
                onDismiss = { showGraphPopup = false },
            )
        }
    }
}

@Composable
private fun CustomDiaryGraphPopup(
    emotionIcon: Int,
    paperDrawableId: Int,
    graphFrameDrawableId: Int,
    metrics: Map<String, Double>,
    recommendation: String,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
    onDismiss: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val normalizedMetrics = customDiaryMetricOrder.associateWith { key -> metrics[key] ?: 0.0 }
    val metricLabels = remember(normalizedMetrics) {
        customDiaryMetricOrder.map { key ->
            val title = customDiaryMetricTitleMap[key] ?: key
            val ko = customDiaryMetricKoMap[key] ?: key
            val score = ((normalizedMetrics[key] ?: 0.0).let { if (it > 1.0) it else it * 100.0 }).toInt()
            "$title $score  ($ko)"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        Box(
            modifier = Modifier
                .offset(x = sx(38f), y = sy(62f))
                .width(sx(316f))
                .height(sy(706f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Image(
                painter = painterResource(id = paperDrawableId),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            Text(
                text = "X",
                color = Color(0xFFB98B70),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                ),
                modifier = Modifier
                    .offset(x = sx(100f), y = sy(13f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )

            Image(
                painter = painterResource(id = emotionIcon),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = sx(24f), y = sy(60f))
                    .size(sx(91.2f)),
            )

            Box(
                modifier = Modifier
                    .offset(x = sx(162f), y = sy(44.5f))
                    .width(sx(129.6f))
                    .height(sy(129.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = graphFrameDrawableId),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )
                CustomDiaryWarmHexagonRadarChart(
                    metrics = normalizedMetrics,
                    modifier = Modifier.size(sx(126f)),
                )
            }

            Column(
                modifier = Modifier
                    .offset(x = sx(28f), y = sy(176f))
                    .width(sx(250f)),
                verticalArrangement = Arrangement.spacedBy(sy(4f)),
            ) {
                metricLabels.forEach { label ->
                    Text(
                        text = label,
                        color = Color(0xFF5A4334),
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AppBodyFamily,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .offset(x = sx(28f), y = sy(334f))
                    .width(sx(250f))
                    .height(sy(270f))
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(sy(12f)),
            ) {
                Text(
                    text = "내일 할 일 추천",
                    color = Color(0xFF2E241D),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = recommendation,
                    color = Color(0xFF5A4334),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AppBodyFamily,
                        lineHeight = 26.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CustomDiaryWarmHexagonRadarChart(
    metrics: Map<String, Double>,
    modifier: Modifier = Modifier,
) {
    val values = customDiaryMetricOrder.map { key ->
        val raw = metrics[key] ?: 0.0
        if (raw > 1.0) (raw / 100.0).coerceIn(0.0, 1.0).toFloat()
        else raw.coerceIn(0.0, 1.0).toFloat()
    }

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = minOf(centerX, centerY)
        val axisCount = values.size
        val angleStep = (2 * PI / axisCount).toFloat()
        val startAngle = -PI.toFloat() / 2f
        val gridColor = Color(0xFFD8B7A4)
        val strokeColor = Color(0xFFD37A6A)
        val fillColor = Color(0xFFE6A191).copy(alpha = 0.32f)
        val pointColor = Color(0xFFC96458)

        for (level in 1..4) {
            val levelRadius = radius * (level / 4f)
            val gridPath = Path()
            for (index in 0 until axisCount) {
                val angle = startAngle + (index * angleStep)
                val x = centerX + levelRadius * cos(angle)
                val y = centerY + levelRadius * sin(angle)
                if (index == 0) gridPath.moveTo(x, y) else gridPath.lineTo(x, y)
            }
            gridPath.close()
            drawPath(
                path = gridPath,
                color = gridColor.copy(alpha = 0.85f),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        for (index in 0 until axisCount) {
            val angle = startAngle + (index * angleStep)
            drawLine(
                color = gridColor.copy(alpha = 0.85f),
                start = Offset(centerX, centerY),
                end = Offset(
                    x = centerX + radius * cos(angle),
                    y = centerY + radius * sin(angle),
                ),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val dataPath = Path()
        values.forEachIndexed { index, value ->
            val angle = startAngle + (index * angleStep)
            val pointRadius = radius * value
            val x = centerX + pointRadius * cos(angle)
            val y = centerY + pointRadius * sin(angle)
            if (index == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()

        drawPath(path = dataPath, color = fillColor)
        drawPath(
            path = dataPath,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx()),
        )

        values.forEachIndexed { index, value ->
            val angle = startAngle + (index * angleStep)
            val pointRadius = radius * value
            drawCircle(
                color = pointColor,
                radius = 3.dp.toPx(),
                center = Offset(
                    x = centerX + pointRadius * cos(angle),
                    y = centerY + pointRadius * sin(angle),
                ),
            )
        }
    }
}

@Composable
private fun CustomDiaryLinedContent(
    text: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val lineHeight = 28.sp
    val lineHeightDp = 24.dp
    val horizontalPadding = 8.dp
    val curveHeight = 7.dp
    val textStyle = TextStyle(
        color = Color(0xFF7B5843),
        fontSize = 14.sp,
        lineHeight = lineHeight,
        fontFamily = AppBodyFamily,
        fontWeight = FontWeight.Medium,
    )
    val lineGapPx = with(density) { lineHeight.toPx() }
    val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
    val availableWidthPx = with(density) { width.toPx() } - (horizontalPaddingPx * 2f)
    val curvedLines = remember(text, availableWidthPx) {
        buildCustomCurvedLines(
            text = text,
            measurer = textMeasurer,
            style = textStyle,
            maxWidthPx = availableWidthPx,
            curveHeightPx = with(density) { curveHeight.toPx() },
        )
    }
    val baseLineCount = 18
    val totalLineCount = maxOf(baseLineCount, curvedLines.size + 2)
    val contentHeight = (lineHeightDp * totalLineCount) + 28.dp
    val textPaint = remember(density) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFF7B5843).toArgb()
            textSize = with(density) { 14.sp.toPx() }
        }
    }
    val textBaselineOffset = remember(density) {
        with(density) { 14.sp.toPx() - 6.dp.toPx() }
    }

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clipToBounds()
            .verticalScroll(scrollState),
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .width(width)
                .height(contentHeight),
        ) {
            val strokeColor = Color(0xFFE7CFC4)
            val curvePx = with(density) { curveHeight.toPx() }
            val topInsetPx = with(density) { 12.dp.toPx() }

            repeat(totalLineCount) { index ->
                val yPx = topInsetPx + textBaselineOffset + (lineGapPx * index)
                val path = Path().apply {
                    moveTo(0f, yPx)
                    quadraticTo(size.width / 2f, yPx - curvePx, size.width, yPx)
                }
                drawPath(
                    path = path,
                    color = strokeColor,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            curvedLines.forEachIndexed { lineIndex, line ->
                val lineTop = topInsetPx + (lineGapPx * lineIndex)
                line.glyphs.forEach { glyph ->
                    drawContext.canvas.nativeCanvas.drawText(
                        glyph.text,
                        horizontalPaddingPx + glyph.x,
                        lineTop + glyph.curveOffsetY + textBaselineOffset,
                        textPaint,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiaryScheduleCard(
    backgroundDrawableId: Int,
    timeText: String,
    titleText: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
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
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = timeText,
                color = Color(0xFF16120F),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                ),
            )
            Text(
                text = titleText,
                color = Color(0xFF16120F),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Black,
                ),
            )
        }
    }
}

@Composable
private fun CustomDiaryIconButton(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    zIndex: Float = 0f,
    onClick: () -> Unit,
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

@Composable
private fun CustomDiaryArrowButton(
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
            .rotate(rotateDegrees)
            .width(width)
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

private fun resolveCustomDiaryDrawableId(
    _context: android.content.Context,
    name: String,
    fallback: Int,
): Int {
    return when (name) {
        "diary_book_open" -> R.drawable.signup1_page_sheet
        "diary_more_collapsed_button" -> R.drawable.checkedbrownbox
        "diary_edit_button" -> R.drawable.checkedbrownbox
        "diary_save_button" -> R.drawable.checkedbrownbox
        "diary_share_button" -> R.drawable.checkedbrownbox
        "diary_left_arrow" -> R.drawable.back_icon1
        "diary_nav_arrow" -> R.drawable.arrow_down_button
        "diary_graph_button" -> R.drawable.profile_menu_icon
        "calendar_add_button" -> R.drawable.profile_menu_icon
        "calendar_schedule_card" -> R.drawable.wood_table_background
        "hexagon_chart_frame" -> R.drawable.profile_menu_icon
        "emotion_happy" -> R.drawable.emotion1
        "emotion_surprised" -> R.drawable.emotion1
        "emotion_angry" -> R.drawable.emotion1
        "emotion_sad" -> R.drawable.emotion1
        "emotion_disgust" -> R.drawable.emotion1
        "emotion_fearful" -> R.drawable.emotion1
        else -> fallback
    }
}

private fun emotionDrawableFor(
    emotion: String,
    context: android.content.Context,
): Int {
    return when (emotion) {
        "happy", "happiness" -> resolveCustomDiaryDrawableId(context, "emotion_happy", R.drawable.emotion1)
        "surprised", "surprise" -> resolveCustomDiaryDrawableId(context, "emotion_surprised", R.drawable.emotion1)
        "angry", "anger" -> resolveCustomDiaryDrawableId(context, "emotion_angry", R.drawable.emotion1)
        "sad", "sadness" -> resolveCustomDiaryDrawableId(context, "emotion_sad", R.drawable.emotion1)
        "disgust" -> resolveCustomDiaryDrawableId(context, "emotion_disgust", R.drawable.emotion1)
        "fearful", "fear" -> resolveCustomDiaryDrawableId(context, "emotion_fearful", R.drawable.emotion1)
        else -> resolveCustomDiaryDrawableId(context, "emotion_happy", R.drawable.emotion1)
    }
}

@Preview(name = "Custom Diary (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Composable
private fun CustomDiaryScreenPreview() {
    CustomDiaryScreen(
        entry = DiaryEntryRes(
            entryId = "entry-1",
            title = "샘플 일기",
            content = "오늘은 반가운 일을 많이 만난 하루였다. 아침부터 마음이 가벼웠고, 작은 일에도 웃음이 났다.\n\n집에 돌아와서는 천천히 하루를 돌아봤다. 사소한 순간들이 모여 좋은 하루를 만들었다는 느낌이 남는다.",
            tags = listOf("산책", "커피"),
            dominantEmotion = "happiness",
            highlights = listOf("회의 정리", "산책 10분"),
            createdAt = "2026-03-16T09:00:00",
        ),
        onBack = {},
        onAddSchedule = {},
        onEdit = {},
        onArchive = {},
        diaryEditState = DiaryEditState.Idle,
    )
}
