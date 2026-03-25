package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.SignupStepNavButton
import com.dailylog.ui.components.fontScale

private const val SignupStep3WidthPx = 380f
private const val SignupStep3HeightPx = 760f

@Composable
fun SignupStep3Screen(
    selectedOption: String,
    statusMessage: String,
    onOptionChange: (String) -> Unit,
    isLoading: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStatusDismiss: () -> Unit,
) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE0B183)),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val availableWidth = this.maxWidth
                SignupStep3Stage(
                    stageWidth = availableWidth,
                    selectedOption = selectedOption,
                    statusMessage = statusMessage,
                    onOptionChange = onOptionChange,
                    isLoading = isLoading,
                    onPrev = onPrev,
                    onNext = onNext,
                    onStatusDismiss = onStatusDismiss,
                )
            }
        }
    }
}

@Composable
fun SignupStep3Screen(
    selectedOption: String,
    onOptionChange: (String) -> Unit,
    isLoading: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    SignupStep3Screen(
        selectedOption = selectedOption,
        statusMessage = "",
        onOptionChange = onOptionChange,
        isLoading = isLoading,
        onPrev = onPrev,
        onNext = onNext,
        onStatusDismiss = {},
    )
}

@Composable
private fun SignupStep3Stage(
    stageWidth: Dp,
    selectedOption: String,
    statusMessage: String,
    onOptionChange: (String) -> Unit,
    isLoading: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStatusDismiss: () -> Unit,
) {
    val baseStageHeight = stageWidth * (SignupStep3HeightPx / SignupStep3WidthPx)
    val verticalScale = 1f
    val cardTextSize = fontScale(18f, stageWidth)
    val navTextSize = fontScale(22f, stageWidth)
    val optionCardHeight = (72.dp * verticalScale).coerceAtLeast(72.dp)
    val optionCardIconSize = (48.dp * verticalScale).coerceAtLeast(48.dp)
    val optionSpacing = (24.dp * verticalScale).coerceAtLeast(24.dp)

    fun sx(value: Float): Dp = stageWidth * (value / SignupStep3WidthPx)
    fun sy(value: Float): Dp = baseStageHeight * (value / SignupStep3HeightPx)

    Box(
        modifier = Modifier
            .width(stageWidth)
            .height(baseStageHeight),
    ) {
        Image(
            painter = painterResource(id = R.drawable.wood_table_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.2f
                    scaleY = 1.2f
                    transformOrigin = TransformOrigin.Center
                },
        )

        SignupStep3ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(36f))
                .width(sx(304f))
                .height(sy(80f)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_page_sheet),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = 0.dp, y = sy(92f))
                .width(stageWidth)
                .height(sy(600f))
                .zIndex(0f),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_pencil),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(6f), y = sy(404f))
                .width(sx(149.5f))
                .height(sx(224.25f))
                .zIndex(0.1f)
                .graphicsLayer {
                    rotationZ = -12f
                },
        )

        Column(
            modifier = Modifier
                .offset(x = sx(44f), y = sy(244f))
                .zIndex(1f)
                .width(sx(290f)),
            verticalArrangement = Arrangement.spacedBy(optionSpacing),
        ) {
            SignupOptionCard(
                text = "꾸준히 일기 써보기",
                iconRes = R.drawable.diary1,
                selected = selectedOption == "PURPOSE_STEADY",
                textSize = cardTextSize,
                cardHeight = optionCardHeight,
                iconSize = optionCardIconSize,
                onClick = { onOptionChange("PURPOSE_STEADY") },
            )
            SignupOptionCard(
                text = "나의 기분을 정리하기",
                iconRes = R.drawable.emotion1,
                selected = selectedOption == "PURPOSE_MOOD",
                textSize = cardTextSize,
                cardHeight = optionCardHeight,
                iconSize = optionCardIconSize,
                onClick = { onOptionChange("PURPOSE_MOOD") },
            )
            SignupOptionCard(
                text = "오늘있었던 일을 정리하기",
                iconRes = R.drawable.calender1,
                selected = selectedOption == "PURPOSE_TODAY",
                textSize = cardTextSize,
                cardHeight = optionCardHeight,
                iconSize = optionCardIconSize,
                onClick = { onOptionChange("PURPOSE_TODAY") },
            )
        }

        SignupStatusPopup(
            message = statusMessage,
            width = sx(285f),
            textSize = fontScale(20f, stageWidth),
            onDismiss = onStatusDismiss,
        )

        SignupStepNavButton(
            text = "이전",
            textSize = navTextSize,
            isLoading = isLoading,
            modifier = Modifier
                .offset(x = sx(30f), y = sy(714f))
                .zIndex(1f)
                .width(sx(118f))
                .height(56.dp),
            onClick = onPrev,
        )

        SignupStepNavButton(
            text = "다음",
            textSize = navTextSize,
            isLoading = isLoading,
            modifier = Modifier
                .offset(x = sx(230f), y = sy(714f))
                .zIndex(1f)
                .width(sx(118f))
                .height(56.dp),
            onClick = onNext,
        )
    }
}

@Composable
private fun SignupStep3ProgressHeader(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.signup1_progress_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(6) { index ->
                Image(
                    painter = painterResource(
                        id = if (index == 2) R.drawable.active_footprint else R.drawable.deactive_footprint,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(if (index == 2) 38.dp else 34.dp),
                )
            }
        }
    }
}

@Composable
private fun SignupOptionCard(
    text: String,
    iconRes: Int,
    selected: Boolean,
    textSize: androidx.compose.ui.unit.TextUnit,
    cardHeight: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (selected) Color(0xFFB18259) else Color(0xFFE6D4C0)
    val backgroundColor = if (selected) Color(0xFFFFFCF6) else Color(0xFFFFFBF7)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(shape)
            .background(backgroundColor)
            .border(width = 2.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (selected) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 18.dp.toPx()
                var startX = -size.height
                while (startX < size.width) {
                    drawLine(
                        color = Color(0x33A7794E),
                        start = Offset(startX, size.height),
                        end = Offset(startX + size.height, 0f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.cornerPathEffect(2f),
                    )
                    startX += step
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(iconSize),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = Color(0xFF221A14),
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = textSize,
            )
        }
    }
}

@Preview(name = "Signup Step3 Preview (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Signup Step3 Preview (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Signup Step3 Preview (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun SignupStep3ScreenPreview() {
    SignupStep3Screen(
        selectedOption = "PURPOSE_STEADY",
        statusMessage = "",
        onOptionChange = {},
        isLoading = false,
        onPrev = {},
        onNext = {},
        onStatusDismiss = {},
    )
}
