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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import java.io.File
import java.io.FileOutputStream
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

private val diaryMetricOrder = listOf(
    "stability",
    "achievement",
    "energy",
    "connection",
    "joy",
    "ease",
)

private val diaryMetricTitleMap = mapOf(
    "stability" to "Stability",
    "achievement" to "Achievement",
    "energy" to "Energy",
    "connection" to "Connection",
    "joy" to "Joy",
    "ease" to "Ease",
)

private val diaryMetricKoMap = mapOf(
    "stability" to "안정감",
    "achievement" to "성취감",
    "energy" to "활력",
    "connection" to "유대감",
    "joy" to "즐거움",
    "ease" to "여유",
)

private fun diaryEmotionLabel(
    emotion: String,
): String = when (emotion.lowercase()) {
    "happy", "happiness" -> "기쁨"
    "surprised", "surprise" -> "놀람"
    "angry", "anger" -> "분노"
    "sad", "sadness" -> "슬픔"
    "disgust" -> "혐오"
    "fearful", "fear" -> "두려움"
    else -> emotion
}

private fun resolveDiaryResultDrawableId(name: String, fallback: Int): Int {
    return when (name) {
        "diary_book_open" -> R.drawable.diary_book_open
        "diary_more_collapsed_button" -> R.drawable.diary_more_collapsed_button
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

    if (currentGlyphs.isNotEmpty() || lines.isEmpty()) {
        flushLine()
    }

    return lines
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun DiaryResultScreen(
    onHome: () -> Unit,
    onCalendar: () -> Unit,
    onGraph: () -> Unit,
    onAttachPhoto: (File) -> Unit,
    onEdit: () -> Unit = {},
    onSave: () -> Unit = {},
    onShare: () -> Unit = {},
) {
    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showGraphPopup by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val openPhotoSourceDialog = { showPhotoSourceDialog = true }
    val closePhotoSourceDialog = { showPhotoSourceDialog = false }
    val openGraphPopup = { showGraphPopup = true }
    val closeGraphPopup = { showGraphPopup = false }
    val background = R.drawable.wood_table_background
    val book = remember {
        resolveDiaryResultDrawableId("diary_book_open", R.drawable.diary_book_open)
    }
    val moreButton = remember {
        resolveDiaryResultDrawableId("diary_more_collapsed_button", R.drawable.diary_more_collapsed_button)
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

    val diaries = remember {
        listOf(
            DiaryResultItem(
                title = "반가운 일로 채워진 하루",
                emotion = "happy",
                content = "오늘은 반가운 일을 많이 만난 하루였다. 아침부터 마음이 가벼웠고, 작은 일에도 웃음이 났다. 점심 이후에는 생각보다 일이 술술 풀려서 성취감도 컸다.\n\n집에 돌아와서는 천천히 하루를 돌아봤다. 특별한 사건이 있던 건 아니지만, 사소한 순간들이 모여 좋은 하루를 만들었다는 느낌이 남는다. 이런 감정을 오래 기억하고 싶다.\n\n오전에는 창문 사이로 들어오는 햇살이 유난히 따뜻하게 느껴졌다. 평소와 다르지 않은 풍경인데도 오늘은 그 장면이 아주 선명하게 기억에 남았다. 커피를 내리는 동안 천천히 숨을 고르고, 오늘 해야 할 일들을 하나씩 정리해보니 막연했던 마음이 조금씩 단단해졌다.\n\n점심 무렵에는 예상보다 일이 빠르게 정리되었다. 미뤄두었던 작업을 끝내고 나니 작은 성취감이 밀려왔고, 그 덕분에 다음 일정까지도 가볍게 이어갈 수 있었다. 누군가와 나눈 짧은 대화도 좋았다. 대단한 내용은 아니었지만, 서로의 하루를 묻고 답하는 그 짧은 순간이 생각보다 오래 마음에 남았다.\n\n저녁에는 집에 돌아와 의자에 앉아 오늘 하루를 다시 떠올렸다. 분주했던 순간도 있었고 잠깐 멈춰 서 있던 순간도 있었지만, 전체적으로는 부드럽고 따뜻한 흐름 안에 있었던 것 같다. 이런 날은 기록으로 남겨두면 나중에 다시 꺼내봤을 때 큰 위로가 될 것 같다.\n\n지금의 나는 아주 대단한 변화를 바라기보다는, 이렇게 작지만 분명한 기쁨을 차곡차곡 쌓아가고 싶다. 오늘의 좋은 감정이 내일의 나에게도 자연스럽게 이어지길 바란다.",
                metrics = mapOf(
                    "stability" to 0.72,
                    "achievement" to 0.85,
                    "energy" to 0.45,
                    "connection" to 0.60,
                    "joy" to 0.78,
                    "ease" to 0.38,
                ),
                recommendedTodo = "오늘은 전반적으로 안정감과 성취감이 높은 흐름이었고, 여유와 활력은 상대적으로 낮게 나타났어요. 하루를 잘 해낸 힘은 충분히 있었지만, 회복을 위한 빈 공간은 조금 부족했던 것으로 보여요.\n\n내일은 해야 할 일을 빠르게 몰아서 하기보다, 오전에 가장 중요한 일 하나만 먼저 끝낸 뒤 짧게 바람을 쐬는 시간을 넣어보는 편이 좋아 보여요.\n\n추천 할 일: 점심 전에 10분만 산책하면서 머리를 환기하기",
                photoCount = 2,
            ),
            DiaryResultItem(
                title = "예상 밖 자극이 많았던 날",
                emotion = "surprised",
                content = "예상하지 못했던 연락을 받아 하루 분위기가 완전히 달라졌다. 순간적으로 놀랐지만, 곧 호기심이 생겼고 새로운 가능성을 상상하게 됐다.\n\n갑작스러운 변화는 늘 긴장되지만, 오늘은 그 안에서 신선한 에너지를 느꼈다.",
                metrics = mapOf(
                    "stability" to 0.55,
                    "achievement" to 0.63,
                    "energy" to 0.69,
                    "connection" to 0.57,
                    "joy" to 0.66,
                    "ease" to 0.42,
                ),
                recommendedTodo = "예상 밖 자극이 많았던 하루라 에너지는 높지만 안정감은 조금 흔들렸어요. 내일은 새롭게 시작하는 일보다 이미 잡아둔 계획을 정리하는 데 집중하면 흐름이 더 안정적일 수 있어요.\n\n추천 할 일: 아침에 내일 일정 우선순위를 3개만 적어두기",
                photoCount = 1,
            ),
            DiaryResultItem(
                title = "조용히 회복이 필요했던 저녁",
                emotion = "sad",
                content = "조용히 지나간 하루였지만 마음 한편이 조금 가라앉아 있었다. 이유를 딱 잘라 말하기는 어렵지만, 익숙한 것들이 멀어진 느낌이 들었다.\n\n그래도 이 감정을 억지로 밀어내지 않고 차분히 바라보려 했다. 그렇게 적어두는 것만으로도 조금은 정리되는 기분이다.",
                metrics = mapOf(
                    "stability" to 0.41,
                    "achievement" to 0.39,
                    "energy" to 0.33,
                    "connection" to 0.47,
                    "joy" to 0.28,
                    "ease" to 0.51,
                ),
                recommendedTodo = "감정의 파도가 크지 않아 보여도 전체적으로 에너지와 즐거움이 낮은 편이에요. 내일은 성과보다 회복 쪽에 무게를 두는 편이 좋겠습니다.\n\n추천 할 일: 저녁에 따뜻한 차를 마시며 15분 동안 아무것도 하지 않기",
                photoCount = 0,
            ),
        )
    }
    var diaryIndex by remember { mutableIntStateOf(0) }
    var isMoreExpanded by remember { mutableIntStateOf(0) }
    val diary = diaries[diaryIndex]
    val diaryDates = remember {
        listOf("2026년 3월 16일", "2026년 3월 15일", "2026년 3월 14일")
    }
    val diaryDateText = diaryDates.getOrElse(diaryIndex) { "2026년 3월 16일" }
    val emotionIcon = remember(diary.emotion) {
        when (diary.emotion) {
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

        Image(
            painter = painterResource(id = book),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(10f), y = sy(94f))
                .width(sx(412f))
                .height(sy(578.5f)),
        )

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
                onClick = onSave,
            )
            IconAssetButton(
                drawableId = shareButton,
                contentDescription = "공유",
                x = moreButtonX,
                y = moreMenuStartY + (moreMenuItemHeight + moreMenuGap) * 2,
                width = moreMenuWidth,
                height = moreMenuItemHeight,
                zIndex = moreMenuZIndex,
                onClick = onShare,
            )
        }

        IconAssetButton(
            drawableId = moreButton,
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
            text = diary.title.ifBlank { "오늘의 일기" },
            color = Color(0xFF8A6247),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
            ),
            modifier = Modifier.offset(x = sx(64f), y = sy(164f)),
        )

        Text(
            text = "첨부 사진 ${diary.photoCount}장",
            color = Color(0xFF8E6C55),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AppBodyFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            ),
            modifier = Modifier.offset(x = sx(64f), y = sy(603f)),
        )

        Image(
            painter = painterResource(id = emotionIcon),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(266f), y = sy(100f))
                .width(sx(60f))
                .height(sy(60f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = openGraphPopup,
                ),
        )

        DiaryLinedContent(
            text = diary.content,
            x = sx(68f),
            y = sy(194f),
            width = sx(232f),
            height = sy(395f),
        )

        IconAssetButton(
            drawableId = photoButton,
            contentDescription = "사진",
            x = sx(28f),
            y = 0.dp,
            width = sx(72.45f),
            height = sy(71.42f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = openPhotoSourceDialog,
        )
        IconAssetButton(
            drawableId = graphButton,
            contentDescription = "그래프",
            x = sx(111f),
            y = 0.dp,
            width = sx(70.38f),
            height = sy(69.35f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = openGraphPopup,
        )
        IconAssetButton(
            drawableId = homeButton,
            contentDescription = "홈",
            x = sx(194f),
            y = 0.dp,
            width = sx(70.38f),
            height = sy(69.35f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = onHome,
        )
        IconAssetButton(
            drawableId = calendarButton,
            contentDescription = "캘린더",
            x = sx(275f),
            y = 0.dp,
            width = sx(68.31f),
            height = sy(70.38f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = onCalendar,
        )

        if (showGraphPopup) {
            DiaryGraphPopup(
                emotionIcon = emotionIcon,
                emotionLabel = diaryEmotionLabel(diary.emotion),
                paperDrawableId = graphPopupPaper,
                graphFrameDrawableId = graphFrame,
                metrics = diary.metrics,
                recommendation = diary.recommendedTodo,
                sx = ::sx,
                sy = ::sy,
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
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
    onDismiss: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var showMetricLabels by remember { mutableStateOf(false) }
    val normalizedMetrics = diaryMetricOrder.associateWith { key -> metrics[key] ?: 0.0 }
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
                    fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.62f,
                ),
                modifier = Modifier.offset(x = sx(26f), y = sy(202f)),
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
                text = "감정 6각 그래프",
                color = Color(0xFF5A4334),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.62f,
                ),
                modifier = Modifier.offset(x = sx(176f), y = sy(202f)),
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
                    .height(if (showMetricLabels) sy(275f) else sy(468f))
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

@Preview(name = "Diary Result (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Diary Result (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Diary Result (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun DiaryResultScreenPreview() {
    DiaryResultScreen(
        onHome = {},
        onCalendar = {},
        onGraph = {},
        onAttachPhoto = {},
    )
}
