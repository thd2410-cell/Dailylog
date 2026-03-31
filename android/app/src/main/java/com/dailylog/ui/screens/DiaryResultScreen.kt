package com.dailylog.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.components.AppBodyFamily
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val diaryResultWidth = 390f
private const val diaryResultHeight = 845f

private data class DiaryResultItem(
    val title: String,
    val emotion: String,
    val content: String,
    val metrics: Map<String, Double>,
    val recommendedTodo: String,
    val photoCount: Int = 0,
)

private data class CurvedGlyph(
    val text: String,
    val x: Float,
    val curveOffsetY: Float,
    val width: Float,
)

private data class CurvedLine(
    val glyphs: List<CurvedGlyph>,
)

private fun buildDiaryWrapTokens(text: String): List<String> {
    return Regex("""\S+\s*""").findAll(text).map { it.value }.toList().ifEmpty { listOf(text) }
}

private fun appendDiaryTokenGlyphs(
    token: String,
    measurer: androidx.compose.ui.text.TextMeasurer,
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

private val diaryMetricOrder = listOf(
    "stability",
    "achievement",
    "energy",
    "connection",
    "joy",
    "ease",
)

private val diaryMetricKoMap = mapOf(
    "stability" to "안정감",
    "achievement" to "성취감",
    "energy" to "활력",
    "connection" to "유대감",
    "joy" to "즐거움",
    "ease" to "여유",
)

private fun diaryRepresentativeMoodLabel(metrics: Map<String, Double>): String {
    val topKey = diaryMetricOrder
        .maxByOrNull { key -> metrics[key] ?: 0.0 }
        ?.takeIf { (metrics[it] ?: 0.0) > 0.0 }
        ?: return "알 수 없음"
    return diaryMetricKoMap[topKey] ?: topKey
}

private fun diaryEmotionLabel(
    emotion: String,
): String = when (emotion.lowercase()) {
    "happy", "happiness" -> "기쁨"
    "surprised", "surprise" -> "놀람"
    "angry", "anger" -> "분노"
    "sad", "sadness" -> "슬픔"
    "disgust" -> "혐오"
    "fearful", "fear" -> "두려움"
    else -> emotion.ifBlank { "중립" }
}

private fun resolveDiaryResultDrawableId(name: String, fallback: Int): Int {
    return when (name) {
        "diary_book_open" -> R.drawable.diary_book_open
        "diary_more_collapsed_button" -> R.drawable.diary_more_collapsed_button
        "diary_more_expanded_button" -> R.drawable.diary_more_expanded_button
        "diary_edit_button" -> R.drawable.diary_edit_button
        "diary_save_button" -> R.drawable.diary_save_button
        "diary_share_button" -> R.drawable.diary_share_button
        "diary_photo_button" -> R.drawable.diary_photo_button
        "diary_graph_button" -> R.drawable.diary_graph_button
        "diary_calendar_button" -> R.drawable.calendar_add_button
        "diary_home_button" -> R.drawable.diary_home_button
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

private fun createDiaryPhotoTempFile(context: Context): File {
    val dir = File(context.cacheDir, "diary_photos").apply { mkdirs() }
    return File.createTempFile("diary_photo_", ".jpg", dir)
}

private fun createDiaryPhotoTempUri(context: Context): Uri {
    val file = createDiaryPhotoTempFile(context)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun copyUriToTempFile(context: Context, uri: Uri): File? = runCatching {
    val target = createDiaryPhotoTempFile(context)
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(target).use { output -> input.copyTo(output) }
    }
    target
}.getOrNull()

private fun DiaryEntryRes.resultRecommendation(): String {
    return activity_recommendation?.recommendationMessage.meaningfulOrNull()
        ?: activity_recommendation?.reasonText.meaningfulOrNull()
        ?: activity_recommendation?.title.meaningfulOrNull()
        ?: "추천활동이 없습니다"
}

private fun DiaryEntryRes.resultMetrics(): Map<String, Double> {
    return when {
        wellnessMetrics.isNotEmpty() -> wellnessMetrics
        moodVector.isNotEmpty() -> moodVector
        else -> emptyMap()
    }
}

private fun String?.normalizeEmotionKey(): String = when (this?.lowercase()) {
    "happiness", "happy" -> "happy"
    "surprise", "surprised" -> "surprised"
    "anger", "angry" -> "angry"
    "sadness", "sad" -> "sad"
    "fear", "fearful" -> "fearful"
    "disgust" -> "disgust"
    else -> "happy"
}

private fun String?.meaningfulOrNull(): String? {
    val normalized = this?.trim().orEmpty()
    if (normalized.isBlank() || normalized.equals("null", ignoreCase = true)) return null
    return normalized
}

private fun DiaryEntryRes.feedbackPopupEmotionKey(): String {
    val fallback = dominantEmotion.normalizeEmotionKey()
    val topEmotion = ekmanEmotions
        .asSequence()
        .map { (key, value) -> key.lowercase() to value }
        .filter { (key, _) -> key != "neutral" }
        .maxByOrNull { (_, value) -> value }
        ?.first
        ?.normalizeEmotionKey()
    return topEmotion ?: fallback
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

private fun DiaryEntryRes?.toDiaryResultDate(): String {
    return this?.displayDateText().orEmpty()
}

private fun DiaryEntryRes.toDiaryResultItem(): DiaryResultItem {
    return DiaryResultItem(
        title = title.ifBlank { "오늘의 일기" },
        emotion = dominantEmotion.normalizeEmotionKey(),
        content = content.ifBlank { body }.ifBlank { "작성된 일기 내용이 없습니다." },
        metrics = resultMetrics(),
        recommendedTodo = resultRecommendation(),
        photoCount = photos.size,
    )
}

private fun buildCurvedLines(
    text: String,
    measurer: androidx.compose.ui.text.TextMeasurer,
    style: TextStyle,
    maxWidthPx: Float,
    curveHeightPx: Float,
): List<CurvedLine> {
    if (maxWidthPx <= 0f) return emptyList()

    val lines = mutableListOf<CurvedLine>()
    val currentGlyphs = mutableListOf<Pair<AnnotatedString, Float>>()
    var currentWidth = 0f

    fun flushLine() {
        var runningX = 0f
        val glyphs = currentGlyphs.map { (annotated, glyphWidth) ->
            val centerX = runningX + (glyphWidth / 2f)
            val normalized = ((centerX / maxWidthPx) - 0.5f) * 2f
            val curve = -curveHeightPx * (1f - (normalized * normalized)).coerceAtLeast(0f)
            CurvedGlyph(
                text = annotated.text,
                x = runningX,
                curveOffsetY = curve,
                width = glyphWidth,
            ).also {
                runningX += glyphWidth
            }
        }
        lines += CurvedLine(glyphs)
        currentGlyphs.clear()
        currentWidth = 0f
    }

    text.split('\n').forEachIndexed { paragraphIndex, paragraph ->
        buildDiaryWrapTokens(paragraph).forEach { token ->
            val tokenWidth = measurer.measure(text = AnnotatedString(token), style = style).size.width.toFloat()
            if (currentWidth + tokenWidth > maxWidthPx && currentGlyphs.isNotEmpty()) {
                flushLine()
            }

            if (tokenWidth > maxWidthPx && currentGlyphs.isEmpty()) {
                currentWidth += appendDiaryTokenGlyphs(token, measurer, style, currentGlyphs)
                flushLine()
            } else {
                currentWidth += appendDiaryTokenGlyphs(token, measurer, style, currentGlyphs)
            }
        }

        if (paragraphIndex < text.split('\n').lastIndex) {
            flushLine()
        }
    }

    if (currentGlyphs.isNotEmpty() || lines.isEmpty()) {
        flushLine()
    }

    return lines
}

@Composable
fun DiaryResultScreen(
    entry: DiaryEntryRes?,
    onHome: () -> Unit,
    onCalendar: () -> Unit,
    onGraph: () -> Unit,
    onCreateEvent: (CalendarEventReq) -> Unit = {},
    onAttachPhoto: (File) -> Unit,
    onEdit: () -> Unit = {},
    onSave: () -> Unit = {},
    onShare: () -> Unit = {},
) {
    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showGraphPopup by remember { mutableStateOf(false) }
    var showNotImplementedDialog by remember { mutableStateOf(false) }
    var isMoreExpanded by remember { mutableIntStateOf(0) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val openPhotoSourceDialog = { showPhotoSourceDialog = true }
    val closePhotoSourceDialog = { showPhotoSourceDialog = false }
    val openGraphPopup = { showGraphPopup = true }
    val closeGraphPopup = { showGraphPopup = false }
    val openNotImplementedDialog = {
        isMoreExpanded = 0
        showNotImplementedDialog = true
    }
    val closeNotImplementedDialog = { showNotImplementedDialog = false }
    val background = R.drawable.wood_table_background
    val book = remember {
        resolveDiaryResultDrawableId("diary_book_open", R.drawable.diary_book_open)
    }
    val moreButton = remember {
        resolveDiaryResultDrawableId("diary_more_collapsed_button", R.drawable.diary_more_collapsed_button)
    }
    val moreButtonExpanded = remember {
        resolveDiaryResultDrawableId("diary_more_expanded_button", R.drawable.diary_more_expanded_button)
    }
    val editButton = remember {
        resolveDiaryResultDrawableId("diary_edit_button", moreButton)
    }
    val saveButton = remember {
        resolveDiaryResultDrawableId("diary_save_button", moreButton)
    }
    val shareButton = remember {
        resolveDiaryResultDrawableId("diary_share_button", moreButton)
    }
    val photoButton = remember {
        resolveDiaryResultDrawableId("diary_photo_button", R.drawable.diary_photo_button)
    }
    val graphButton = remember {
        resolveDiaryResultDrawableId("diary_graph_button", R.drawable.diary_graph_button)
    }
    val calendarButton = remember {
        resolveDiaryResultDrawableId("diary_calendar_button", R.drawable.calendar_add_button)
    }
    val homeButton = remember {
        resolveDiaryResultDrawableId("diary_home_button", R.drawable.diary_home_button)
    }
    val graphPopupPaper = R.drawable.login_background2
    val graphFrame = remember {
        resolveDiaryResultDrawableId("hexagon_chart_frame", R.drawable.hexagon_chart_frame)
    }
    val diary = remember(entry) { entry?.toDiaryResultItem() }
    val diaryDateText = remember(entry?.sessionDate, entry?.createdAt) { entry.toDiaryResultDate().orEmpty() }
    var autoAddedTomorrowAction by rememberSaveable(entry?.entryId, entry?.updatedAt) { mutableStateOf(false) }
    val titleEmotion = remember(entry?.ekmanEmotions, entry?.dominantEmotion) {
        entry?.feedbackPopupEmotionKey() ?: "happy"
    }
    val emotionIcon = remember(titleEmotion) {
        when (titleEmotion) {
            "happy" -> resolveDiaryResultDrawableId("emotion_happy", R.drawable.emotion_happy)
            "surprised" -> resolveDiaryResultDrawableId("emotion_surprised", R.drawable.emotion_surprised)
            "angry" -> resolveDiaryResultDrawableId("emotion_angry", R.drawable.emotion_angry)
            "sad" -> resolveDiaryResultDrawableId("emotion_sad", R.drawable.emotion_sad)
            "disgust" -> resolveDiaryResultDrawableId("emotion_disgust", R.drawable.emotion_disgust)
            "fearful" -> resolveDiaryResultDrawableId("emotion_fearful", R.drawable.emotion_fearful)
            else -> resolveDiaryResultDrawableId("emotion_happy", R.drawable.emotion_happy)
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            copyUriToTempFile(context, uri)?.let(onAttachPhoto)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            pendingCameraUri?.let { uri ->
                copyUriToTempFile(context, uri)?.let(onAttachPhoto)
            }
        }
        pendingCameraUri = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = createDiaryPhotoTempUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    if (showPhotoSourceDialog) {
        PhotoSourceDialog(
            onDismiss = closePhotoSourceDialog,
            confirmButton = {
                TextButton(onClick = {
                    closePhotoSourceDialog()
                    galleryLauncher.launch("image/*")
                }) {
                    Text("갤러리")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    closePhotoSourceDialog()
                    val uri = createDiaryPhotoTempUri(context)
                    pendingCameraUri = uri
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("카메라")
                }
            },
            title = { Text("사진 첨부") },
            text = { Text("사진을 가져올 방식을 선택하세요.") },
        )
    }

    if (showNotImplementedDialog) {
        androidx.compose.material3.AlertDialog(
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
        fun sx(px: Float): Dp = (availableWidth.value * (px / diaryResultWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / diaryResultHeight)).dp
        val moreButtonX = sx(257f)
        val moreButtonY = sy(37.35f)
        val moreMenuWidth = sx(94f)
        val moreMenuItemHeight = sy(42f)
        val moreMenuGap = sy(4f)
        val moreMenuStartY = moreButtonY + sy(42f)
        val moreMenuZIndex = if (showGraphPopup) 0f else 3f

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        if (entry == null || diary == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color(0xFF8A6247))
            }
            return@BoxWithConstraints
        }

        LaunchedEffect(entry.entryId, entry.updatedAt) {
            if (autoAddedTomorrowAction) return@LaunchedEffect
            entry.recommendedScheduleRequest()?.let { req ->
                onCreateEvent(req)
                autoAddedTomorrowAction = true
            }
        }

        val titleText = diary.title.ifBlank { "오늘의 일기" }
        val titleWidth = sx(232f)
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
        val contentHeight = (sy(395f) - titleLayout.extraHeight).coerceAtLeast(sy(240f))

        Image(
            painter = painterResource(id = book),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(10f), y = sy(94f))
                .width(sx(412f))
                .height(sy(578.5f)),
        )

        if (entry.photos.isNotEmpty()) {
            DiaryPhotoStickerSection(
                photos = entry.photos,
                x = sx(44f),
                y = sy(122f),
                cardWidth = sx(300f),
                cardHeight = sy(474f),
            )
        }

        if (isMoreExpanded == 1) {
            IconAssetButton(
                drawableId = editButton,
                contentDescription = "편집",
                x = moreButtonX,
                y = moreMenuStartY,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = onEdit,
            )
            IconAssetButton(
                drawableId = saveButton,
                contentDescription = "저장",
                x = moreButtonX,
                y = moreMenuStartY + moreMenuItemHeight + moreMenuGap,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = openNotImplementedDialog,
            )
            IconAssetButton(
                drawableId = shareButton,
                contentDescription = "공유",
                x = moreButtonX,
                y = moreMenuStartY + (moreMenuItemHeight + moreMenuGap) * 2,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = openNotImplementedDialog,
            )
        }

        IconAssetButton(
            drawableId = if (isMoreExpanded == 1) moreButtonExpanded else moreButton,
            contentDescription = "더보기",
            x = moreButtonX,
            y = moreButtonY,
            width = moreMenuWidth,
            height = sy(38f),
            zIndex = moreMenuZIndex,
            onClick = { isMoreExpanded = if (isMoreExpanded == 0) 1 else 0 },
        )

        Text(
            text = diaryDateText,
            color = Color(0xFF7A5540),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            ),
            modifier = Modifier.offset(x = sx(128f), y = sy(116f)),
        )

        Text(
            text = titleText,
            color = Color(0xFF8A6247),
            style = titleStyle,
            modifier = Modifier
                .offset(x = titleStartX, y = titleStartY)
                .width(titleWidth),
        )

        val emotionPainter = painterResource(id = emotionIcon)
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

        DiaryLinedContent(
            text = diary.content,
            x = sx(68f),
            y = contentTop,
            width = sx(232f),
            height = contentHeight,
        )

        IconAssetButton(
            drawableId = graphButton,
            contentDescription = "그래프",
            x = sx(70f),
            y = 0.dp,
            width = sx(70.38f),
            height = sy(69.35f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(52f)),
            onClick = {
                openGraphPopup()
            },
        )
        IconAssetButton(
            drawableId = homeButton,
            contentDescription = "홈",
            x = sx(160f),
            y = 0.dp,
            width = sx(70.38f),
            height = sy(69.35f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(52f)),
            onClick = onHome,
        )
        IconAssetButton(
            drawableId = calendarButton,
            contentDescription = "캘린더",
            x = sx(250f),
            y = 0.dp,
            width = sx(68.31f),
            height = sy(70.38f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(52f)),
            onClick = onCalendar,
        )

        if (showGraphPopup) {
            val popupEmotion = entry.feedbackPopupEmotionKey()
            val recommendedScheduleRequest = entry.activityRecommendationScheduleRequest()
            DiaryGraphPopup(
                emotionIcon = when (popupEmotion) {
                    "happy" -> resolveDiaryResultDrawableId("emotion_happy", R.drawable.emotion_happy)
                    "surprised" -> resolveDiaryResultDrawableId("emotion_surprised", R.drawable.emotion_surprised)
                    "angry" -> resolveDiaryResultDrawableId("emotion_angry", R.drawable.emotion_angry)
                    "sad" -> resolveDiaryResultDrawableId("emotion_sad", R.drawable.emotion_sad)
                    "disgust" -> resolveDiaryResultDrawableId("emotion_disgust", R.drawable.emotion_disgust)
                    "fearful" -> resolveDiaryResultDrawableId("emotion_fearful", R.drawable.emotion_fearful)
                    else -> resolveDiaryResultDrawableId("emotion_happy", R.drawable.emotion_happy)
                },
                emotionLabel = diaryEmotionLabel(popupEmotion),
                paperDrawableId = graphPopupPaper,
                graphFrameDrawableId = graphFrame,
                metrics = diary.metrics,
                recommendation = diary.recommendedTodo,
                addEnabled = recommendedScheduleRequest != null,
                sx = ::sx,
                sy = ::sy,
                onAdd = {
                    recommendedScheduleRequest?.let { req -> onCreateEvent(req) }
                    closeGraphPopup()
                },
                onDismiss = closeGraphPopup,
            )
        }
    }
}

@Composable
private fun PhotoSourceDialog(
    onDismiss: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(292.dp)
                .height(264.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = 46.dp)
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ProvidePhotoSourceTextStyle(
                            color = Color(0xFF6F4B37),
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                        ) {
                            title()
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ProvidePhotoSourceTextStyle(
                            color = Color(0xFF8B6753),
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        ) {
                            text()
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFE8C6AA), RoundedCornerShape(18.dp))
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProvidePhotoSourceTextStyle(
                            color = Color(0xFF6A4A36),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ) {
                            dismissButton()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFF0D7BE), RoundedCornerShape(18.dp))
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProvidePhotoSourceTextStyle(
                            color = Color(0xFF6A4A36),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ) {
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProvidePhotoSourceTextStyle(
    color: Color,
    fontWeight: FontWeight,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit = fontSize,
    content: @Composable () -> Unit,
) {
    androidx.compose.material3.ProvideTextStyle(
        value = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = AppBodyFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = lineHeight,
            color = color,
            textAlign = TextAlign.Center,
        ),
        content = content,
    )
}

@Composable
private fun DiaryGraphPopup(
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
    val normalizedMetrics = diaryMetricOrder.associateWith { key -> metrics[key] ?: 0.0 }
    val representativeMood = remember(normalizedMetrics) { diaryRepresentativeMoodLabel(normalizedMetrics) }
    val metricLabels = remember(normalizedMetrics) {
        diaryMetricOrder.map { key ->
            val ko = diaryMetricKoMap[key] ?: key
            val score = ((normalizedMetrics[key] ?: 0.0) * 100).toInt()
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
                DiaryWarmHexagonRadarChart(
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
private fun DiaryWarmHexagonRadarChart(
    metrics: Map<String, Double>,
    modifier: Modifier = Modifier,
) {
    val values = diaryMetricOrder.map { key ->
        val raw = metrics[key] ?: 0.0
        if (raw > 1.0) (raw / 100.0).coerceIn(0.0, 1.0).toFloat()
        else raw.coerceIn(0.0, 1.0).toFloat()
    }

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = minOf(centerX, centerY) * 1.0f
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
private fun DiaryLinedContent(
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
    val horizontalPadding = 8.dp
    val curveHeight = 4.5.dp
    val lineGapPx = with(density) { lineHeight.toPx() }
    val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
    val availableWidthPx = with(density) { width.toPx() } - (horizontalPaddingPx * 2f)
    val baseLineCount = 18
    val curvedLines = remember(text, availableWidthPx) {
        buildCurvedLines(
            text = text,
            measurer = textMeasurer,
            style = TextStyle(
                color = Color(0xFF7B5843),
                fontSize = 20.sp,
                lineHeight = lineHeight,
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Medium,
                lineBreak = LineBreak.Paragraph,
            ),
            maxWidthPx = availableWidthPx,
            curveHeightPx = with(density) { curveHeight.toPx() },
        )
    }
    val totalLineCount = maxOf(baseLineCount, curvedLines.size + 2)
    val contentHeight = with(density) { (lineGapPx * totalLineCount).toDp() } + 34.dp
    val textPaint = remember(density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
                .height(contentHeight)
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
private fun IconAssetButton(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    rotation: Float = 0f,
    zIndex: Float = 0f,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .rotate(rotation)
            .zIndex(zIndex)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}
