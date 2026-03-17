package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily

private const val tutorialCanvasWidth = 390f
private const val tutorialCanvasHeight = 844f

private data class HomeTutorialStep(
    val drawableId: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val bubbleX: Float,
    val bubbleY: Float,
    val bubbleWidth: Float,
    val description: String,
)

private val HomeTutorialSteps = listOf(
    HomeTutorialStep(
        drawableId = R.drawable.cat,
        x = 77f,
        y = 626f,
        width = 87f,
        height = 122f,
        bubbleX = 76f,
        bubbleY = 367f,
        bubbleWidth = 222f,
        description = "일기 작성을 도와주는 캐릭터입니다.\n터치로 대화를 시작할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.diary,
        x = 187f,
        y = 644f,
        width = 80f,
        height = 38f,
        bubbleX = 74f,
        bubbleY = 352f,
        bubbleWidth = 236f,
        description = "일기장을 누르면 최근 일기를\n빠르게 확인할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.wall_calendar,
        x = 33f,
        y = 116f,
        width = 118f,
        height = 163f,
        bubbleX = 164f,
        bubbleY = 332f,
        bubbleWidth = 166f,
        description = "벽 달력을 누르면 일정과 감정을\n캘린더에서 확인할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.arrow_down_button,
        x = 280f,
        y = 23f,
        width = 80f,
        height = 80f,
        bubbleX = 84f,
        bubbleY = 160f,
        bubbleWidth = 218f,
        description = "오른쪽 위 버튼으로 메뉴를 열면\n프로필과 주요 기능으로 이동할 수 있습니다.",
    ),
)

@Composable
fun MainRoomTutorialScreen(
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    var stepIndex by rememberSaveable { mutableStateOf(0) }
    val step = HomeTutorialSteps[stepIndex]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / tutorialCanvasWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / tutorialCanvasHeight)).dp

        MainRoomScene(
            sx = ::sx,
            sy = ::sy,
            menuExpanded = false,
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(3f),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (stepIndex > 0) stepIndex -= 1
                        },
                    ),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (stepIndex < HomeTutorialSteps.lastIndex) stepIndex += 1
                        },
                    ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(2f)
                .background(Color(0xCC000000)),
        )

        TutorialHighlight(
            step = step,
            sx = ::sx,
            sy = ::sy,
        )

        TutorialBubble(
            step = step,
            sx = ::sx,
            sy = ::sy,
        )

        if (stepIndex > 0) {
            TutorialArrowButton(
                modifier = Modifier
                    .zIndex(6f)
                    .align(Alignment.CenterStart)
                    .offset(x = sx(14f)),
                direction = ArrowDirection.Left,
                onClick = { stepIndex -= 1 },
            )
        }

        if (stepIndex < HomeTutorialSteps.lastIndex) {
            TutorialArrowButton(
                modifier = Modifier
                    .zIndex(6f)
                    .align(Alignment.CenterEnd)
                    .offset(x = -sx(14f)),
                direction = ArrowDirection.Right,
                onClick = { stepIndex += 1 },
            )
        }

        Box(
            modifier = Modifier
                .zIndex(6f)
                .align(Alignment.BottomCenter)
                .offset(y = -sy(28f))
                .background(Color(0xFDFBF7F1), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                text = "${stepIndex + 1}/${HomeTutorialSteps.size}",
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A3418),
            )
        }

        Image(
            painter = painterResource(id = R.drawable.exit_button),
            contentDescription = "도움말 닫기",
            modifier = Modifier
                .zIndex(6f)
                .align(Alignment.BottomEnd)
                .offset(x = -sx(18f), y = -sy(26f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                )
                .width(sx(62f))
                .height(sy(62f)),
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
private fun MainRoomScene(
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
    menuExpanded: Boolean,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        TutorialSceneImage(R.drawable.wall_calendar, sx(33f), sy(116f), sx(118f), sy(163f))

        Box(
            modifier = Modifier
                .offset(x = sx(193f), y = sy(141f))
                .width(sx(142f))
                .height(sy(140f))
                .zIndex(0f),
        ) {
            Image(
                painter = painterResource(id = R.drawable.moonlit_garden_background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = sy(3f))
                    .width(sx(104f))
                    .height(sy(102f)),
            )
            Image(
                painter = painterResource(id = R.drawable.window_culten),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }

        TutorialSceneImage(R.drawable.rug, ((sx(390f) - sx(461f)) / 2), sy(652f), sx(461f), sy(162f))
        TutorialSceneImage(R.drawable.flowerpot, sx(9f), sy(637f), sx(45f), sy(66f))
        TutorialSceneImage(R.drawable.circular_sofa, sx(253f), sy(619f), sx(122f), sy(79f))
        TutorialSceneImage(R.drawable.cat, sx(77f), sy(626f), sx(87f), sy(122f))
        TutorialSceneImage(R.drawable.wood_table, sx(168f), sy(648f), sx(124f), sy(70f))
        TutorialSceneImage(R.drawable.diary, sx(187f), sy(644f), sx(80f), sy(38f), zIndex = 1f)
        TutorialSceneImage(
            if (menuExpanded) R.drawable.arrow_up_button else R.drawable.arrow_down_button,
            sx(280f),
            sy(23f),
            sx(80f),
            sy(80f),
            zIndex = 3f,
        )
    }
}

@Composable
private fun TutorialSceneImage(
    drawableId: Int,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    zIndex: Float = 0f,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(zIndex)
            .offset(x = x, y = y)
            .width(width)
            .height(height),
    )
}

@Composable
private fun TutorialHighlight(
    step: HomeTutorialStep,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    TutorialSceneImage(
        drawableId = step.drawableId,
        x = sx(step.x),
        y = sy(step.y),
        width = sx(step.width),
        height = sy(step.height),
        zIndex = 4f,
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val left = size.width * (step.x / tutorialCanvasWidth)
        val top = size.height * (step.y / tutorialCanvasHeight)
        val width = size.width * (step.width / tutorialCanvasWidth)
        val height = size.height * (step.height / tutorialCanvasHeight)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left - 8f, top - 8f),
            size = androidx.compose.ui.geometry.Size(width + 16f, height + 16f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
            style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))),
        )
    }
}

@Composable
private fun TutorialBubble(
    step: HomeTutorialStep,
    sx: (Float) -> Dp,
    sy: (Float) -> Dp,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val start = Offset(
            x = size.width * ((step.x + (step.width * 0.52f)) / tutorialCanvasWidth),
            y = size.height * ((step.y + (step.height * 0.08f)) / tutorialCanvasHeight),
        )
        val end = Offset(
            x = size.width * ((step.bubbleX + 52f) / tutorialCanvasWidth),
            y = size.height * ((step.bubbleY + 108f) / tutorialCanvasHeight),
        )
        drawLine(
            color = Color.White,
            start = start,
            end = end,
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }

    Box(
        modifier = Modifier
            .zIndex(5f)
            .offset(x = sx(step.bubbleX), y = sy(step.bubbleY))
            .width(sx(step.bubbleWidth))
            .background(Color.White, RoundedCornerShape(2.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = step.description,
            color = Color(0xFF2B241F),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

private enum class ArrowDirection { Left, Right }

@Composable
private fun TutorialArrowButton(
    modifier: Modifier = Modifier,
    direction: ArrowDirection,
    onClick: () -> Unit,
) {
    val triangleShape = GenericShape { size, _ ->
        if (direction == ArrowDirection.Left) {
            moveTo(size.width, 0f)
            lineTo(0f, size.height / 2f)
            lineTo(size.width, size.height)
        } else {
            moveTo(0f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(0f, size.height)
        }
        close()
    }

    Box(
        modifier = modifier
            .size(28.dp)
            .background(Color(0xFFF7EEDF), triangleShape)
            .border(1.5.dp, Color(0xFFD6B788), triangleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

@Preview(name = "Main Room Tutorial (19.5:9)", showBackground = true, device = "spec:width=390dp,height=845dp,dpi=420")
@Preview(name = "Main Room Tutorial (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Main Room Tutorial (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun MainRoomTutorialScreenPreview() {
    MaterialTheme {
        MainRoomTutorialScreen(onClose = {})
    }
}
