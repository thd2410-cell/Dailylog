package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.components.AppBodyFamily
import kotlinx.coroutines.delay
import java.time.LocalDate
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

private fun representativeMoodLabel(metrics: Map<String, Double>): String {
    val topKey = customDiaryMetricOrder
        .maxByOrNull { key -> metrics[key] ?: 0.0 }
        ?.takeIf { (metrics[it] ?: 0.0) > 0.0 }
        ?: return "알 수 없음"
    return customDiaryMetricKoMap[topKey] ?: topKey
}

private data class CustomCurvedGlyph(
    val text: String,
    val x: Float,
    val curveOffsetY: Float,
    val width: Float,
)

private data class CustomCurvedLine(
    val glyphs: List<CustomCurvedGlyph>,
)

private fun buildCustomWrapTokens(text: String): List<String> {
    return Regex("""\S+\s*""").findAll(text).map { it.value }.toList().ifEmpty { listOf(text) }
}

private fun appendCustomTokenGlyphs(
    token: String,
    measurer: TextMeasurer,
    style: TextStyle,
    currentGlyphs: MutableList<Pair<AnnotatedString, Float>>,
): Float {
    var appendedWidth = 0f
    token.forEach { char ->
        val annotated = AnnotatedString(char.toString())
        val glyphWidth = measurer.measure(text = annotated, style = style).size.width.toFloat()
        currentGlyphs += annotated to glyphWidth
        appendedWidth += glyphWidth
    }
    return appendedWidth
}

private fun buildCustomCurvedLines(
    text: String,
    measurer: TextMeasurer,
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

    text.split('\n').forEachIndexed { paragraphIndex, paragraph ->
        buildCustomWrapTokens(paragraph).forEach { token ->
            val tokenWidth = measurer.measure(text = AnnotatedString(token), style = style).size.width.toFloat()
            if (currentWidth + tokenWidth > maxWidthPx && currentGlyphs.isNotEmpty()) {
                flushLine()
            }

            if (tokenWidth > maxWidthPx && currentGlyphs.isEmpty()) {
                currentWidth += appendCustomTokenGlyphs(token, measurer, style, currentGlyphs)
                flushLine()
            } else {
                currentWidth += appendCustomTokenGlyphs(token, measurer, style, currentGlyphs)
            }
        }

        if (paragraphIndex < text.split('\n').lastIndex) {
            flushLine()
        }
    }

    if (currentGlyphs.isNotEmpty() || lines.isEmpty()) flushLine()
    return lines
}

@Composable
fun CustomDiaryScreen(
    entry: DiaryEntryRes,
    scheduledEvents: List<CalendarEventRes>,
    isEntryNavigationLoading: Boolean = false,
    onBack: () -> Unit,
    onCreateEvent: (CalendarEventReq) -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    hasPrevEntry: Boolean = false,
    hasNextEntry: Boolean = false,
    onPrevEntry: (() -> Unit)? = null,
    onNextEntry: (() -> Unit)? = null,
) {
    var isMoreExpanded by remember { mutableIntStateOf(0) }
    var showArchiveConfirm by remember { mutableStateOf(false) }
    var showGraphPopup by remember { mutableStateOf(false) }
    var showNotImplementedDialog by remember { mutableStateOf(false) }
    val openArchiveConfirm = { showArchiveConfirm = true }
    val closeArchiveConfirm = { showArchiveConfirm = false }
    val openGraphPopup = { showGraphPopup = true }
    val closeGraphPopup = { showGraphPopup = false }
    val openNotImplementedDialog = {
        isMoreExpanded = 0
        showNotImplementedDialog = true
    }
    val closeNotImplementedDialog = { showNotImplementedDialog = false }

    val background = R.drawable.wood_table_background
    val book = remember {
        resolveCustomDiaryDrawableId("diary_book_open", R.drawable.diary_book_open)
    }
    val moreButton = remember {
        resolveCustomDiaryDrawableId("diary_more_collapsed_button", R.drawable.diary_more_collapsed_button)
    }
    val moreButtonExpanded = remember {
        resolveCustomDiaryDrawableId("diary_more_expanded_button", R.drawable.diary_more_expanded_button)
    }
    val editButton = remember {
        resolveCustomDiaryDrawableId("diary_edit_button", moreButton)
    }
    val saveButton = remember {
        resolveCustomDiaryDrawableId("diary_save_button", moreButton)
    }
    val shareButton = remember {
        resolveCustomDiaryDrawableId("diary_share_button", moreButton)
    }
    val leftNavArrow = remember {
        resolveCustomDiaryDrawableId("diary_left_arrow", R.drawable.diary_left_arrow)
    }
    val navArrow = remember {
        resolveCustomDiaryDrawableId("diary_nav_arrow", R.drawable.diary_nav_arrow)
    }
    val graphButton = remember {
        resolveCustomDiaryDrawableId("diary_graph_button", R.drawable.diary_graph_button)
    }
    val addButton = remember {
        resolveCustomDiaryDrawableId("calendar_add_button", R.drawable.calendar_add_button)
    }
    val scheduleUpButton = R.drawable.arrow_up_button
    val scheduleDownButton = R.drawable.arrow_down_button
    val scheduleCard = remember {
        resolveCustomDiaryDrawableId("calendar_schedule_card", R.drawable.calendar_schedule_card)
    }
    val graphPopupPaper = R.drawable.login_background2
    val graphFrame = remember {
        resolveCustomDiaryDrawableId("hexagon_chart_frame", R.drawable.hexagon_chart_frame)
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = closeArchiveConfirm,
            title = { Text("일기 보관", fontFamily = AppBodyFamily) },
            text = { Text("이 일기를 보관함으로 이동할까요?", fontFamily = AppBodyFamily) },
            confirmButton = {
                TextButton(onClick = {
                    closeArchiveConfirm()
                    onArchive()
                }) {
                    Text("보관", fontFamily = AppBodyFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = closeArchiveConfirm) {
                    Text("취소", fontFamily = AppBodyFamily)
                }
            },
        )
    }

    if (showNotImplementedDialog) {
        AlertDialog(
            onDismissRequest = closeNotImplementedDialog,
            title = { Text("안내", fontFamily = AppBodyFamily) },
            text = { Text("아직 구현되지 않은 기능입니다.", fontFamily = AppBodyFamily) },
            confirmButton = {
                TextButton(onClick = closeNotImplementedDialog) {
                    Text("확인", fontFamily = AppBodyFamily)
                }
            },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        val availableWidth = this.maxWidth
        val availableHeight = this.maxHeight
        fun sx(px: Float): Dp = (availableWidth.value * (px / customDiaryWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / customDiaryHeight)).dp
        val bookTopY = sy(97.35f)
        val bookHeight = sy(558f)
        val moreButtonX = sx(257f)
        val moreButtonY = sy(37.35f)
        val moreMenuWidth = sx(94f)
        val moreMenuItemHeight = sy(42f)
        val moreMenuGap = sy(4f)
        val moreMenuStartY = moreButtonY + sy(42f)
        val moreMenuZIndex = if (showGraphPopup) 0f else 3f
        val titleText = entry.title.ifBlank { "오늘의 일기" }
        val titleWidth = sx(234f)
        val titleStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = AppBodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineBreak = LineBreak.Paragraph,
        )
        val titleLayout = rememberDiaryTitleLayoutMetrics(
            title = titleText,
            maxWidth = titleWidth,
            style = titleStyle,
        )
        val titleSingleLineHeight = (titleLayout.height - titleLayout.extraHeight).coerceAtLeast(24.dp)
        val titleStartX = sx(64f)
        val titleStartY = sy(164f)
        val titleEmojiGap = sx(8f)
        val contentTop = sy(194f) + titleLayout.extraHeight
        val contentHeight = (sy(370f) - titleLayout.extraHeight).coerceAtLeast(sy(220f))
        val titleEmotion = remember(entry.ekmanEmotions, entry.dominantEmotion) { entry.feedbackPopupEmotionKey() }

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
                .offset(x = sx(14f), y = sy(36f))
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
                x = moreButtonX,
                y = moreMenuStartY,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = onEdit,
            )
            CustomDiaryIconButton(
                drawableId = saveButton,
                contentDescription = "보관",
                x = moreButtonX,
                y = moreMenuStartY + moreMenuItemHeight + moreMenuGap,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = openNotImplementedDialog,
            )
            CustomDiaryIconButton(
                drawableId = shareButton,
                contentDescription = "그래프",
                x = moreButtonX,
                y = moreMenuStartY + (moreMenuItemHeight + moreMenuGap) * 2,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = openNotImplementedDialog,
            )
        }

        CustomDiaryIconButton(
            drawableId = if (isMoreExpanded == 1) moreButtonExpanded else moreButton,
            contentDescription = "더보기",
            x = moreButtonX,
            y = moreButtonY,
            width = moreMenuWidth,
            height = sy(38f),
            zIndex = moreMenuZIndex,
            onClick = { isMoreExpanded = if (isMoreExpanded == 0) 1 else 0 },
        )

        Image(
            painter = painterResource(id = book),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(10f), y = bookTopY)
                .width(sx(412f))
                .height(bookHeight),
        )

        Row(
            modifier = Modifier
                .offset(x = sx(96f), y = sy(117f))
                .width(sx(182f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CustomDiaryArrowButton(
                drawableId = leftNavArrow,
                rotateDegrees = 0f,
                width = sx(18f),
                height = sy(18f),
                onClick = { onPrevEntry?.invoke() },
                enabled = hasPrevEntry,
            )
            Text(
                text = entry.displayDateText(),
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
                onClick = { onNextEntry?.invoke() },
                enabled = hasNextEntry,
            )
        }

        Text(
            text = titleText,
            color = Color(0xFF8A6247),
            style = titleStyle,
            modifier = Modifier
                .offset(x = titleStartX, y = titleStartY)
                .width(titleWidth),
        )

        DiaryPhotoStickerSection(
            photos = entry.photos,
            x = sx(34f),
            y = sy(118f),
            cardWidth = sx(332f),
            cardHeight = sy(548f),
        )

        val emotionPainter = painterResource(id = emotionDrawableFor(titleEmotion))
        val emotionAspectRatio = if (emotionPainter.intrinsicSize.height > 0f) {
            emotionPainter.intrinsicSize.width / emotionPainter.intrinsicSize.height
        } else {
            1f
        }
        Image(
            painter = emotionPainter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = titleStartX + titleLayout.firstLineWidth + titleEmojiGap, y = titleStartY)
                .height(titleSingleLineHeight)
                .aspectRatio(emotionAspectRatio)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = openGraphPopup,
                ),
        )

        CustomDiaryLinedContent(
            text = entry.content,
            x = sx(57f),
            y = contentTop,
            width = sx(273.6f),
            height = contentHeight,
        )

        val recommendedSchedule = remember(entry.entryId, entry.activity_recommendation) {
            entry.recommendedScheduleCardInfo()
        }
        val recommendedScheduleRequest = remember(entry.entryId, entry.activity_recommendation) {
            entry.activityRecommendationScheduleRequest()
        }

        DiaryScheduleCard(
            backgroundDrawableId = scheduleCard,
            timeText = recommendedSchedule.first,
            titleText = recommendedSchedule.second,
            x = sx(28f),
            y = sy(651.05f),
            width = sx(334f),
            height = sy(74f),
        )

        CustomDiaryIconButton(
            drawableId = graphButton,
            contentDescription = "그래프",
            x = sx(110f),
            y = 0.dp,
            width = sx(72f),
            height = sy(72f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(37f)),
            onClick = openGraphPopup,
        )

        CustomDiaryIconButton(
            drawableId = addButton,
            contentDescription = "추가",
            x = sx(236f),
            y = 0.dp,
            width = sx(72f),
            height = sy(72f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(37f)),
            onClick = {
                recommendedScheduleRequest?.let(onCreateEvent)
            },
        )

        if (showGraphPopup) {
            val popupEmotion = entry.feedbackPopupEmotionKey()
            CustomDiaryGraphPopup(
                emotionIcon = emotionDrawableFor(popupEmotion),
                emotionLabel = emotionLabelFor(popupEmotion),
                paperDrawableId = graphPopupPaper,
                graphFrameDrawableId = graphFrame,
                metrics = entry.wellnessMetrics,
                recommendation = entry.activity_recommendation?.recommendationMessage.meaningfulOrNull()
                    ?: entry.activity_recommendation?.reasonText.meaningfulOrNull()
                    ?: entry.activity_recommendation?.title.meaningfulOrNull()
                    ?: "추천활동이 없습니다",
                addEnabled = recommendedScheduleRequest != null,
                sx = ::sx,
                sy = ::sy,
                onAdd = {
                    recommendedScheduleRequest?.let(onCreateEvent)
                    closeGraphPopup()
                },
                onDismiss = closeGraphPopup,
            )
        }

        if (isEntryNavigationLoading) {
            DiaryEntryNavigationLoadingOverlay()
        }
    }
}

@Composable
private fun DiaryEntryNavigationLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(
                color = Color(0xFFF2D5A4),
                strokeWidth = 6.dp,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

@Composable
private fun CustomDiaryGraphPopup(
    emotionIcon: Int,
    emotionLabel: String,
    paperDrawableId: Int,
    graphFrameDrawableId: Int,
    metrics: Map<String, Double>,
    recommendation: String,
    addEnabled: Boolean,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var showMetricLabels by remember { mutableStateOf(false) }
    val normalizedMetrics = customDiaryMetricOrder.associateWith { key -> metrics[key] ?: 0.0 }
    val representativeMood = remember(normalizedMetrics) { representativeMoodLabel(normalizedMetrics) }
    val metricLabels = remember(normalizedMetrics) {
        customDiaryMetricOrder.map { key ->
            val ko = customDiaryMetricKoMap[key] ?: key
            val score = ((normalizedMetrics[key] ?: 0.0).let { if (it > 1.0) it else it * 100.0 }).toInt()
            "$ko: $score"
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
                .offset(x = sx(16f), y = sy(34f))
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
                    .offset(x = sx(24f), y = sy(68f))
                    .size(sx(129.6f)),
            )

            Text(
                text = "오늘의 감정: $emotionLabel",
                color = Color(0xFF5A4334),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.458f,
                ),
                modifier = Modifier.offset(x = sx(16f), y = sy(202f)),
            )

            Box(
                modifier = Modifier
                    .offset(x = sx(162f), y = sy(68f))
                    .width(sx(129.6f))
                    .height(sy(129.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = graphFrameDrawableId),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showMetricLabels = !showMetricLabels },
                        ),
                )
                CustomDiaryWarmHexagonRadarChart(
                    metrics = normalizedMetrics,
                    modifier = Modifier
                        .size(sx(126f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showMetricLabels = !showMetricLabels },
                        ),
                )
            }

            Text(
                text = "대표 기분: $representativeMood",
                color = Color(0xFF5A4334),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.458f,
                ),
                modifier = Modifier.offset(x = sx(172f), y = sy(202f)),
            )

            if (showMetricLabels) {
                Column(
                    modifier = Modifier
                        .offset(x = sx(28f), y = sy(251f))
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
                                fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.44f,
                            ),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .offset(x = sx(28f), y = if (showMetricLabels) sy(411f) else sy(238f))
                    .width(sx(250f))
                    .height(if (showMetricLabels) sy(210f) else sy(400f))
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(sy(12f)),
            ) {
                Text(
                    text = "내일 할 일 추천",
                    color = Color(0xFF2E241D),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.8f,
                    ),
                )
                Text(
                    text = recommendation,
                    color = Color(0xFF5A4334),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AppBodyFamily,
                        lineHeight = 31.sp,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize * 1.8f,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = sx(98f), y = sy(628f))
                    .width(sx(120f))
                    .height(sy(44f))
                    .background(
                        color = if (addEnabled) Color(0xFFE8C6AA) else Color(0xFFD8CFC8),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .clickable(
                        enabled = addEnabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onAdd,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "추가",
                    color = if (addEnabled) Color(0xFF6A4A36) else Color(0xFF8F857E),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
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
    val lineHeight = 34.sp
    val lineHeightDp = 30.dp
    val horizontalPadding = 8.dp
    val curveHeight = 5.5.dp
    val textStyle = TextStyle(
        color = Color(0xFF7B5843),
        fontSize = 20.sp,
        lineHeight = lineHeight,
        fontFamily = AppBodyFamily,
        fontWeight = FontWeight.Medium,
        lineBreak = LineBreak.Paragraph,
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
    val contentHeight = (lineHeightDp * totalLineCount) + 86.dp
    val textPaint = remember(density) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFF7B5843).toArgb()
            textSize = with(density) { 20.sp.toPx() }
        }
    }
    val textBaselineOffset = remember(density) {
        with(density) { 20.sp.toPx() - 8.dp.toPx() }
    }

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clipToBounds()
            .verticalScroll(scrollState),
    ) {
        Canvas(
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
            if (timeText.isBlank()) {
                Text(
                    text = titleText,
                    modifier = Modifier.width(width - 44.dp),
                    color = Color(0xFF16120F),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    ),
                )
            } else {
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
}

@Composable
private fun ScheduleArrowButton(
    drawableId: Int,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

@Composable
private fun CustomDiaryIconButton(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    zIndex: Float = 0f,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = modifier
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
    enabled: Boolean = true,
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
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

private fun resolveCustomDiaryDrawableId(
    name: String,
    fallback: Int,
): Int {
    return when (name) {
        "diary_book_open" -> R.drawable.diary_book_open
        "diary_more_collapsed_button" -> R.drawable.diary_more_collapsed_button
        "diary_more_expanded_button" -> R.drawable.diary_more_expanded_button
        "diary_edit_button" -> R.drawable.diary_edit_button
        "diary_save_button" -> R.drawable.diary_save_button
        "diary_share_button" -> R.drawable.diary_share_button
        "diary_left_arrow" -> R.drawable.diary_left_arrow
        "diary_nav_arrow" -> R.drawable.diary_nav_arrow
        "diary_graph_button" -> R.drawable.diary_graph_button
        "calendar_add_button" -> R.drawable.calendar_add_button
        "calendar_schedule_card" -> R.drawable.calendar_schedule_card
        "hexagon_chart_frame" -> R.drawable.hexagon_chart_frame
        "emotion_happy" -> R.drawable.emotion_happy
        "emotion_surprised" -> R.drawable.emotion_surprised
        "emotion_angry" -> R.drawable.emotion_angry
        "emotion_sad" -> R.drawable.emotion_sad
        "emotion_disgust" -> R.drawable.emotion_disgust
        "emotion_fearful" -> R.drawable.emotion_fearful
        else -> fallback
    }
}

private fun emotionDrawableFor(
    emotion: String,
): Int {
    return when (emotion) {
        "happy", "happiness" -> resolveCustomDiaryDrawableId("emotion_happy", R.drawable.emotion_happy)
        "surprised", "surprise" -> resolveCustomDiaryDrawableId("emotion_surprised", R.drawable.emotion_surprised)
        "angry", "anger" -> resolveCustomDiaryDrawableId("emotion_angry", R.drawable.emotion_angry)
        "sad", "sadness" -> resolveCustomDiaryDrawableId("emotion_sad", R.drawable.emotion_sad)
        "disgust" -> resolveCustomDiaryDrawableId("emotion_disgust", R.drawable.emotion_disgust)
        "fearful", "fear" -> resolveCustomDiaryDrawableId("emotion_fearful", R.drawable.emotion_fearful)
        else -> resolveCustomDiaryDrawableId("emotion_happy", R.drawable.emotion_happy)
    }
}

private fun emotionLabelFor(
    emotion: String,
): String {
    return when (emotion.lowercase()) {
        "happy", "happiness" -> "기쁨"
        "surprised", "surprise" -> "놀람"
        "angry", "anger" -> "분노"
        "sad", "sadness" -> "슬픔"
        "disgust" -> "혐오"
        "fearful", "fear" -> "두려움"
        else -> emotion
    }
}

private fun DiaryEntryRes.feedbackPopupEmotionKey(): String {
    val fallback = dominantEmotion.lowercase()
    val topEmotion = ekmanEmotions
        .asSequence()
        .map { (key, value) -> key.lowercase() to value }
        .filter { (key, _) -> key != "neutral" }
        .maxByOrNull { (_, value) -> value }
        ?.first
        ?.takeIf { it.isNotBlank() }
    return when (topEmotion ?: fallback) {
        "happiness", "happy" -> "happy"
        "surprise", "surprised" -> "surprised"
        "anger", "angry" -> "angry"
        "sadness", "sad" -> "sad"
        "fear", "fearful" -> "fearful"
        "disgust" -> "disgust"
        else -> "happy"
    }
}

private fun String?.meaningfulOrNull(): String? {
    val normalized = this?.trim().orEmpty()
    if (normalized.isBlank() || normalized.equals("null", ignoreCase = true)) return null
    return normalized
}

private fun DiaryEntryRes.recommendedScheduleRequest(): CalendarEventReq? {
    val hasSchedule = tomorrowAction["has_schedule"] as? Boolean ?: false
    if (!hasSchedule) return null
    val content = tomorrowAction["schedule_content"]?.toString()?.trim()?.takeIf(String::isNotBlank)
        ?: return null
    return CalendarEventReq(
        dateLocal = tomorrowAction["date_local"]?.toString()?.takeIf { it.isNotBlank() }
            ?: LocalDate.now().plusDays(1).toString(),
        title = content,
        description = "AI가 체크인 대화에서 추출한 일정",
        startTime = tomorrowAction["start_time"]?.toString()?.takeIf { it.isNotBlank() },
        endTime = tomorrowAction["end_time"]?.toString()?.takeIf { it.isNotBlank() },
    )
}

private fun DiaryEntryRes.activityRecommendationScheduleRequest(): CalendarEventReq? {
    val title = activity_recommendation?.title.meaningfulOrNull()
        ?: activity_recommendation?.reasonText.meaningfulOrNull()
        ?: activity_recommendation?.recommendationMessage.meaningfulOrNull()
        ?: return null
    return CalendarEventReq(
        dateLocal = LocalDate.now().plusDays(1).toString(),
        title = title,
        description = activity_recommendation?.reasonText.meaningfulOrNull()
            ?: "AI 추천 활동",
        startTime = null,
        endTime = null,
    )
}

private fun DiaryEntryRes.recommendedScheduleCardInfo(): Pair<String, String> {
    val recommendation = activity_recommendation?.title.meaningfulOrNull()
        ?: activity_recommendation?.reasonText.meaningfulOrNull()
        ?: activity_recommendation?.recommendationMessage.meaningfulOrNull()
    if (recommendation.isNullOrBlank()) {
        return "" to "추천 일정이 없습니다."
    }
    return "추천 활동" to recommendation
}

private fun DiaryEntryRes.sessionDateDisplayDate(): String {
    return displayDateRaw()
}
