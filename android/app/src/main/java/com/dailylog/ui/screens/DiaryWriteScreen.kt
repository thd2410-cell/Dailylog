package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
) {
    val maxSkips = 2
    val totalQuestions = 7
    val context = LocalContext.current
    var skipRemaining by remember { mutableStateOf(maxSkips) }
    var isAnswering by remember { mutableStateOf(false) }

    LaunchedEffect(currentQuestion, isLoadingQuestion, isFinishing) {
        if (currentQuestion.isNotBlank() && !isLoadingQuestion && !isFinishing) {
            ttsManager?.speak(currentQuestion)
        }
    }

    LaunchedEffect(isAnswering, canFinish, isFinishing) {
        if (isAnswering && !canFinish && !isFinishing) {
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

    val normalizedProgress = progressCount.coerceIn(0, totalQuestions)
    val progressFraction = normalizedProgress.toFloat() / totalQuestions.toFloat()
    val currentQuestionText = when {
        isFinishing -> "일기를 생성하고 있어요..."
        isLoadingQuestion -> "질문을 불러오는 중..."
        canFinish -> "질문을 모두 확인했어요. 완료 버튼으로 결과 페이지를 볼 수 있어요."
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
            x = sx(17f),
            y = sy(36f),
            width = sx(38f),
            height = sy(38f),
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
        ) {
            Image(
                painter = painterResource(id = questionBox),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            if (isLoadingQuestion) {
                CircularProgressIndicator(
                    modifier = Modifier.offset(x = sx(120f), y = sy(90f)),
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
                    ),
                    modifier = Modifier
                        .offset(x = sx(16f), y = sy(66f))
                        .width(sx(286f))
                        .clickable(
                            enabled = !canFinish && !isLoadingQuestion && !isFinishing,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!canFinish && !isFinishing) {
                                onAnswer("넘어가기")
                            }
                        },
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
            enabled = skipRemaining > 0 && !canFinish && !isLoadingQuestion && !isFinishing,
            onClick = {
                if (skipRemaining > 0 && !canFinish) {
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
            enabled = !canFinish && !isLoadingQuestion && !isFinishing,
            backgroundColor = if (isAnswering) Color(0xFFE18E8A) else Color(0xFFF1D0A9),
            disabledBackgroundColor = if (isAnswering) Color(0xFFE6C1BE) else Color(0xFFE3D5C6),
            contentColor = if (isAnswering) Color(0xFF7A1F1A) else Color(0xFF4F3C2C),
            disabledContentColor = if (isAnswering) Color(0xFFB07E79) else Color(0xFF9F8A76),
            onClick = { isAnswering = !isAnswering },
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

@Preview(name = "Diary Write (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Diary Write (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Diary Write (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun DiaryWriteScreenPreview() {
    DiaryWriteScreen(
        currentQuestion = "오늘 하루에서 가장 먼저 떠오르는 장면은 무엇인가요?",
        isLoadingQuestion = false,
        progressCount = 3,
        canFinish = false,
        isFinishing = false,
        onAnswer = {},
        onSkipQuestion = {},
        onResetSession = {},
        onBack = {},
        onDone = {},
    )
}
