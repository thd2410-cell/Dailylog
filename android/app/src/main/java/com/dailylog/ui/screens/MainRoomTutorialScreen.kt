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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.ui.components.AppBodyFamily
import kotlin.math.PI
import kotlin.math.sin
import java.time.YearMonth

private const val tutorialCanvasWidth = 390f
private const val tutorialCanvasHeight = 844f
private const val tutorialBubbleWiggleFrequency = 0.75f
private const val tutorialBubbleWiggleAmount = 0.50f
private const val tutorialBubbleSmoothness = 0.50f
private val tutorialBubbleColor = Color.White

private data class HomeTutorialStep(
    val drawableId: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val bubbleX: Float,
    val bubbleY: Float,
    val bubbleWidth: Float,
    val connectorInsetFraction: Float = 0.18f,
    val description: String,
)

private val HomeTutorialSteps = listOf(
    HomeTutorialStep(
        drawableId = R.drawable.cat,
        x = 0f,
        y = 420f,
        width = 240.12f,
        height = 336.72f,
        bubbleX = 86f,
        bubbleY = 326f,
        bubbleWidth = 222f,
        description = "일기 작성을 도와주는 캐릭터입니다.\n터치로 대화를 시작할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.diary,
        x = 185f,
        y = 620f,
        width = 184f,
        height = 87.4f,
        bubbleX = 74f,
        bubbleY = 352f,
        bubbleWidth = 236f,
        connectorInsetFraction = 0.5f,
        description = "일기장을 누르면 최근 일기를\n빠르게 확인할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.image_15,
        x = 19.5f,
        y = 104f,
        width = 351f,
        height = 326.82f,
        bubbleX = 164f,
        bubbleY = 332f,
        bubbleWidth = 166f,
        description = "벽 달력을 누르면 일정과 감정을\n캘린더에서 확인할 수 있습니다.",
    ),
    HomeTutorialStep(
        drawableId = R.drawable.arrow_down_button,
        x = 305f,
        y = 32f,
        width = 55f,
        height = 55f,
        bubbleX = 84f,
        bubbleY = 160f,
        bubbleWidth = 218f,
        connectorInsetFraction = 0.38f,
        description = "오른쪽 위 버튼으로 메뉴를 열면\n프로필과 주요 기능으로 이동할 수 있습니다.",
    ),
)

private val tutorialCalendarEntries = listOf(
    CalendarItem(date = "2026-03-03", entryId = "device:tutorial-1", title = "산책"),
    CalendarItem(date = "2026-03-08", entryId = "device:tutorial-2", title = "카페"),
    CalendarItem(date = "2026-03-14", entryId = "device:tutorial-3", title = "독서"),
    CalendarItem(date = "2026-03-19", entryId = "device:tutorial-4", title = "일기"),
    CalendarItem(date = "2026-03-24", entryId = "device:tutorial-5", title = "운동"),
)

@Composable
private fun TutorialWallCalendar(
    x: Dp,
    y: Dp,
    width: Dp,
    zIndex: Float,
) {
    MainWallCalendar(
        month = YearMonth.of(2026, 3),
        entries = tutorialCalendarEntries,
        holidayDates = setOf("2026-03-01"),
        x = x,
        y = y,
        width = width,
        onClick = {},
        zIndex = zIndex,
    )
}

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

        Column(
            modifier = Modifier
                .offset(x = sx(20f), y = sy(28f))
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
                text = "2026.03.22",
                color = Color(0xFFA36C3E),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 21.12.sp,
                ),
            )
        }

        TutorialWallCalendar(
            x = sx(19.5f),
            y = sy(104f),
            width = sx(351f),
            zIndex = 0f,
        )

        TutorialSceneImage(R.drawable.rug, ((sx(390f) - sx(461f)) / 2), sy(652f), sx(461f), sy(162f))
        TutorialSceneImage(R.drawable.flowerpot, sx(319f), sy(548f), sx(67.5f), sy(99f))
        TutorialSceneImage(R.drawable.cat, sx(0f), sy(420f), sx(240.12f), sy(336.72f), zIndex = 0.5f)
        TutorialSceneImage(R.drawable.wood_table, sx(150f), sy(620f), sx(245.52f), sy(138.6f), zIndex = 0.8f)
        TutorialSceneImage(R.drawable.diary, sx(185f), sy(620f), sx(184f), sy(87.4f), zIndex = 1f)
        TutorialSceneImage(
            if (menuExpanded) R.drawable.arrow_up_button else R.drawable.arrow_down_button,
            sx(305f),
            sy(32f),
            sx(55f),
            sy(55f),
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
    if (step.drawableId == R.drawable.image_15) {
        TutorialWallCalendar(
            x = sx(step.x),
            y = sy(step.y),
            width = sx(step.width),
            zIndex = 4f,
        )
    } else {
        TutorialSceneImage(
            drawableId = step.drawableId,
            x = sx(step.x),
            y = sy(step.y),
            width = sx(step.width),
            height = sy(step.height),
            zIndex = 4f,
        )
    }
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
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f),
    ) {
        val density = LocalDensity.current
        val bubbleMaxWidth = sx(step.bubbleWidth)
        var measuredBubbleSize by remember(step.description) { mutableStateOf(IntSize.Zero) }
        val measuredBubbleWidth = with(density) { measuredBubbleSize.width.toDp() }
        val measuredBubbleHeight = with(density) { measuredBubbleSize.height.toDp() }
        val bubbleWidth = measuredBubbleWidth.takeIf { measuredBubbleSize.width > 0 } ?: bubbleMaxWidth
        val bubbleHeight = measuredBubbleHeight.takeIf { measuredBubbleSize.height > 0 } ?: 120.dp
        val desiredBubbleX = sx(step.bubbleX)
        val desiredBubbleY = sy(step.bubbleY)
        val targetX = sx(step.x)
        val targetY = sy(step.y)
        val targetWidth = sx(step.width)
        val targetHeight = sy(step.height)
        val horizontalMargin = 12.dp
        val verticalMargin = 16.dp
        val maxBubbleX = (maxWidth - bubbleWidth - horizontalMargin).coerceAtLeast(horizontalMargin)
        val maxBubbleY = (maxHeight - bubbleHeight - verticalMargin).coerceAtLeast(verticalMargin)
        val desiredClampedX = desiredBubbleX.coerceIn(horizontalMargin, maxBubbleX)
        val desiredClampedY = desiredBubbleY.coerceIn(verticalMargin, maxBubbleY)
        val overlapsTarget =
            desiredClampedX < targetX + targetWidth &&
                desiredClampedX + bubbleWidth > targetX &&
                desiredClampedY < targetY + targetHeight &&
                desiredClampedY + bubbleHeight > targetY
        val bubbleY = if (overlapsTarget) {
            val aboveY = (targetY - bubbleHeight - 18.dp).coerceAtLeast(verticalMargin)
            val belowY = (targetY + targetHeight + 18.dp).coerceAtMost(maxBubbleY)
            if (aboveY > verticalMargin || targetY > maxHeight / 2) aboveY else belowY
        } else {
            desiredClampedY
        }
        val bubbleX = desiredClampedX

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(10f),
        ) {
            val bubbleLeft = with(density) { bubbleX.toPx() }
            val bubbleTop = with(density) { bubbleY.toPx() }
            val bubbleWidthPx = with(density) { bubbleWidth.toPx() }
            val bubbleHeightPx = with(density) { bubbleHeight.toPx() }
            val targetRect = Rect(
                left = size.width * (step.x / tutorialCanvasWidth),
                top = size.height * (step.y / tutorialCanvasHeight),
                right = size.width * ((step.x + step.width) / tutorialCanvasWidth),
                bottom = size.height * ((step.y + step.height) / tutorialCanvasHeight),
            )
            val bubbleRect = Rect(
                left = bubbleLeft,
                top = bubbleTop,
                right = bubbleLeft + bubbleWidthPx,
                bottom = bubbleTop + bubbleHeightPx,
            )
            val start = insetTowardCenter(
                point = nearestEdgePoint(targetRect, bubbleRect.center),
                rect = targetRect,
                fraction = step.connectorInsetFraction,
            )
            val end = nearestEdgePoint(bubbleRect, targetRect.center)

            drawLine(
                color = tutorialBubbleColor,
                start = start,
                end = end,
                strokeWidth = 15f,
                cap = StrokeCap.Round,
            )
        }

        Box(
            modifier = Modifier
                .zIndex(11f)
                .offset(x = bubbleX, y = bubbleY)
                .widthIn(max = bubbleMaxWidth)
                .wrapContentHeight()
                .drawBehind {
                    drawPath(
                        path = createWobbleRectPath(
                            left = 3f,
                            top = 3f,
                            width = size.width - 6f,
                            height = size.height - 6f,
                            wiggleFrequency = tutorialBubbleWiggleFrequency,
                            wiggleAmount = tutorialBubbleWiggleAmount,
                            smoothness = tutorialBubbleSmoothness,
                        ),
                        color = tutorialBubbleColor,
                        style = Stroke(
                            width = 30f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
                .onGloballyPositioned { measuredBubbleSize = it.size },
        ) {
            Text(
                text = step.description,
                color = tutorialBubbleColor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 40.sp,
                ),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            )
        }
    }
}

private fun nearestEdgePoint(rect: Rect, target: Offset): Offset {
    val clampedX = target.x.coerceIn(rect.left, rect.right)
    val clampedY = target.y.coerceIn(rect.top, rect.bottom)
    val candidates = listOf(
        Offset(clampedX, rect.top),
        Offset(clampedX, rect.bottom),
        Offset(rect.left, clampedY),
        Offset(rect.right, clampedY),
    )
    return candidates.minByOrNull { candidate ->
        val dx = candidate.x - target.x
        val dy = candidate.y - target.y
        (dx * dx) + (dy * dy)
    } ?: rect.center
}

private fun insetTowardCenter(
    point: Offset,
    rect: Rect,
    fraction: Float,
): Offset {
    val center = rect.center
    return Offset(
        x = point.x + ((center.x - point.x) * fraction),
        y = point.y + ((center.y - point.y) * fraction),
    )
}

private fun createWobbleRectPath(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    wiggleFrequency: Float,
    wiggleAmount: Float,
    smoothness: Float,
): Path {
    val amplitude = width.coerceAtMost(height) * 0.028f * wiggleAmount
    val horizontalSegments = (10 + (8 * wiggleFrequency)).toInt().coerceAtLeast(10)
    val verticalSegments = (6 + (6 * wiggleFrequency)).toInt().coerceAtLeast(6)
    val points = mutableListOf<Offset>()

    for (index in 0..horizontalSegments) {
        val progress = index / horizontalSegments.toFloat()
        points += Offset(
            x = left + (width * progress),
            y = top + (sin(progress * PI.toFloat() * 3f) * amplitude),
        )
    }

    for (index in 1..verticalSegments) {
        val progress = index / verticalSegments.toFloat()
        points += Offset(
            x = left + width + (sin(progress * PI.toFloat() * 2.5f) * amplitude),
            y = top + (height * progress),
        )
    }

    for (index in 1..horizontalSegments) {
        val progress = index / horizontalSegments.toFloat()
        points += Offset(
            x = left + width - (width * progress),
            y = top + height + (sin(progress * PI.toFloat() * 3.2f) * amplitude),
        )
    }

    for (index in 1 until verticalSegments) {
        val progress = index / verticalSegments.toFloat()
        points += Offset(
            x = left + (sin(progress * PI.toFloat() * 2.7f) * amplitude),
            y = top + height - (height * progress),
        )
    }

    val path = Path()
    path.moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val previous = points[index - 1]
        val current = points[index]
        val mid = Offset(
            x = previous.x + (current.x - previous.x) * smoothness,
            y = previous.y + (current.y - previous.y) * smoothness,
        )
        path.quadraticBezierTo(previous.x, previous.y, mid.x, mid.y)
    }
    path.close()
    return path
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

@Preview(name = "Main Room Tutorial (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Main Room Tutorial (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Main Room Tutorial (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun MainRoomTutorialScreenPreview() {
    MaterialTheme {
        MainRoomTutorialScreen(onClose = {})
    }
}
