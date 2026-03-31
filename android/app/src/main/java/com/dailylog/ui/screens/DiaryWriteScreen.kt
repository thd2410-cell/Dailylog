package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.util.AsrManager
import com.dailylog.util.TtsManager
import kotlinx.coroutines.delay

private const val diaryWriteWidth = 390f
private const val diaryWriteHeight = 845f

private fun resolveDiaryWriteDrawableId(name: String, fallback: Int): Int {
    return when (name) {
        "diary_cat_face" -> R.drawable.diary_cat_face
        "diary_progress_cat" -> R.drawable.loading_cat_frame_010
        "diary_question_box" -> R.drawable.diary_question_box
        "diary_write_background" -> R.drawable.diary_write_background
        else -> fallback
    }
}

@Composable
fun DiaryWriteScreen(
    currentQuestion: String,
    isLoadingQuestion: Boolean,
    progressCount: Int,
    canFinish: Boolean,
    isFinishing: Boolean,
    onAnswer: (String) -> Unit,
    onSkipQuestion: () -> Unit,
    onResetSession: () -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
    asrManager: AsrManager? = null,
    ttsManager: TtsManager? = null,
    micEnabled: Boolean = true,
) {
    val maxSkips = 2
    val completionThreshold = 7
    val context = LocalContext.current
    var skipRemaining by remember { mutableStateOf(maxSkips) }
    var isAnswering by remember { mutableStateOf(false) }

    LaunchedEffect(currentQuestion, isLoadingQuestion, isFinishing) {
        if (currentQuestion.isNotBlank() && !isLoadingQuestion && !isFinishing) {
            ttsManager?.speak(currentQuestion)
        }
    }

    LaunchedEffect(isAnswering, progressCount, isFinishing) {
        if (isAnswering && progressCount < completionThreshold && !isFinishing) {
            asrManager?.startListening { text ->
                if (text.isNotBlank()) {
                    isAnswering = false
                    onAnswer(text)
                }
            }
        } else {
            asrManager?.stopListening()
        }
    }

    val catFace = remember {
        resolveDiaryWriteDrawableId("diary_cat_face", R.drawable.diary_cat_face)
    }
    val progressCat = remember {
        resolveDiaryWriteDrawableId("diary_progress_cat", R.drawable.loading_cat_frame_010)
    }
    val questionBox = remember {
        resolveDiaryWriteDrawableId("diary_question_box", R.drawable.diary_question_box)
    }
    val background = remember {
        resolveDiaryWriteDrawableId("diary_write_background", R.drawable.diary_write_background)
    }
    val progressCatFrames = remember(context) {
        (0 until 30).mapNotNull { index ->
            val resId = context.resources.getIdentifier(
                "loading_cat_frame_${index.toString().padStart(3, '0')}",
                "drawable",
                context.packageName,
            )
            resId.takeIf { it != 0 }
        }.ifEmpty { listOf(progressCat) }
    }
    var progressCatFrameIndex by remember(progressCatFrames) { mutableStateOf(0) }
    LaunchedEffect(progressCatFrames) {
        if (progressCatFrames.isEmpty()) return@LaunchedEffect
        while (true) {
            progressCatFrameIndex = (progressCatFrameIndex + 1) % progressCatFrames.size
            delay(47)
        }
    }

    val progressCatPainter = painterResource(id = progressCatFrames[progressCatFrameIndex])
    val progressCatIntrinsicSize = progressCatPainter.intrinsicSize
    val progressCatAspectRatio = if (progressCatIntrinsicSize.height > 0f) {
        progressCatIntrinsicSize.width / progressCatIntrinsicSize.height
    } else {
        1f
    }

    val normalizedProgress = progressCount.coerceIn(0, completionThreshold)
    val progressFraction = normalizedProgress.toFloat() / completionThreshold.toFloat()
    val currentQuestionText = when {
        isLoadingQuestion -> "질문을 불러오는 중..."
        else -> currentQuestion
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        fun sx(px: Float): Dp = (availableWidth.value * (px / diaryWriteWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / diaryWriteHeight)).dp

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        IconImageButton(
            drawableId = R.drawable.back_icon1,
            contentDescription = "뒤로가기",
            x = sx(14f),
            y = sy(36f),
            width = sx(60f),
            height = sy(60f),
            onClick = onBack,
        )

        LabelButton(
            label = "세션 초기화",
            x = sx(257f),
            y = sy(36f),
            width = sx(108f),
            height = sy(36f),
            enabled = !isFinishing,
            backgroundColor = Color(0xFFE8B7B2),
            disabledBackgroundColor = Color(0xFFE3D5C6),
            contentColor = Color(0xFF5C2B26),
            disabledContentColor = Color(0xFF9F8A76),
            onClick = {
                isAnswering = false
                skipRemaining = maxSkips
                onResetSession()
            },
        )

        Image(
            painter = painterResource(id = catFace),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(43f), y = sy(109f))
                .width(sx(306f))
                .height(sy(204f)),
        )

        Box(
            modifier = Modifier
                .offset(x = sx(32f), y = sy(382f))
                .width(sx(325f))
                .height(sy(173f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = questionBox),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            if (isLoadingQuestion) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFFB79A76),
                )
            } else {
                Text(
                    text = currentQuestionText,
                    color = Color(0xFF5B4737),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.8f,
                        lineHeight = 31.sp,
                        lineBreak = LineBreak.Paragraph,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.None,
                        ),
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = sx(18f), end = sx(22f))
                        .width(sx(285f))
                        .clickable(
                            enabled = !isLoadingQuestion && !isFinishing,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!isFinishing) {
                                onAnswer("넘어가기")
                            }
                        },
                    textAlign = TextAlign.Start,
                )
            }
        }

        Box(
            modifier = Modifier
                .offset(x = sx(65f), y = sy(649f))
                .width(sx(260f))
                .height(sy(6f))
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFFD9C6B3)),
        ) {
            Box(
                modifier = Modifier
                    .width(sx(260f) * progressFraction)
                    .height(sy(6f))
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFFB79A76)),
            )
        }

        val progressCatHeight = 50f
        val progressCatWidth = progressCatHeight * progressCatAspectRatio
        val progressCatX = (65f + (260f * progressFraction) - (progressCatWidth / 2f) - 10f)
            .coerceIn(65f - (progressCatWidth / 2f), 325f - (progressCatWidth / 2f))
        Image(
            painter = progressCatPainter,
            contentDescription = "진행 게이지 고양이",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(progressCatX), y = sy(590f))
                .height(sy(progressCatHeight))
                .aspectRatio(progressCatAspectRatio),
        )

        LabelButton(
            label = "스킵 $skipRemaining",
            x = sx(47f),
            y = sy(705f),
            width = sx(61f),
            height = sy(48.1f),
            enabled = skipRemaining > 0 && !isLoadingQuestion && !isFinishing,
            onClick = {
                if (skipRemaining > 0 && !isFinishing) {
                    skipRemaining -= 1
                    onSkipQuestion()
                }
            },
        )

        LabelButton(
            label = if (isAnswering) "답변종료" else "답변시작",
            x = sx(143f),
            y = sy(705f),
            width = sx(104f),
            height = sy(48.1f),
            enabled = micEnabled && !isLoadingQuestion && !isFinishing,
            backgroundColor = if (isAnswering) Color(0xFFE18E8A) else Color(0xFFF1D0A9),
            disabledBackgroundColor = if (isAnswering) Color(0xFFE6C1BE) else Color(0xFFE3D5C6),
            contentColor = if (isAnswering) Color(0xFF7A1F1A) else Color(0xFF4F3C2C),
            disabledContentColor = if (isAnswering) Color(0xFFB07E79) else Color(0xFF9F8A76),
            onClick = {
                if (micEnabled) {
                    isAnswering = !isAnswering
                }
            },
        )

        LabelButton(
            label = "완료",
            x = sx(285f),
            y = sy(705f),
            width = sx(61f),
            height = sy(48.1f),
            enabled = canFinish && !isFinishing,
            onClick = {
                if (canFinish && !isFinishing) {
                    onDone()
                }
            },
        )

        if (isFinishing) {
            DiaryGeneratingOverlay(
                frames = progressCatFrames,
                frameIndex = progressCatFrameIndex,
            )
        }
    }
}

@Composable
private fun DiaryGeneratingOverlay(
    frames: List<Int>,
    frameIndex: Int,
) {
    var dotCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            dotCount = (dotCount + 1) % 4
            delay(420)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 42.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            if (frames.isNotEmpty()) {
                Image(
                    painter = painterResource(id = frames[frameIndex % frames.size]),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(260.dp),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.cat),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(220.dp),
                )
            }

            Text(
                text = "일기를 생성 중입니다" + ".".repeat(dotCount),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                ),
                modifier = Modifier.offset(y = (-20).dp),
            )
        }
    }
}

@Composable
private fun IconImageButton(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

@Composable
private fun LabelButton(
    label: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    enabled: Boolean = true,
    backgroundColor: Color = Color(0xFFF1D0A9),
    disabledBackgroundColor: Color = Color(0xFFE3D5C6),
    contentColor: Color = Color(0xFF4F3C2C),
    disabledContentColor: Color = Color(0xFF9F8A76),
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(if (enabled) backgroundColor else disabledBackgroundColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) contentColor else disabledContentColor,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelMedium.fontSize * 1.56f,
            ),
        )
    }
}
