package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

private const val SignupStep4WidthPx = 380f
private const val SignupStep4HeightPx = 760f

private data class InterestItem(val codeId: String, val displayText: String)

private val SignupInterests = listOf(
    InterestItem("INTEREST_SING", "노래"),
    InterestItem("INTEREST_GAME", "게임"),
    InterestItem("INTEREST_RUNNING", "러닝"),
    InterestItem("INTEREST_WEBTOON", "웹툰"),
    InterestItem("INTEREST_PET", "반려동물"),
    InterestItem("INTEREST_SNS", "SNS"),
    InterestItem("INTEREST_HEALTH", "건강"),
    InterestItem("INTEREST_READING", "독서"),
    InterestItem("INTEREST_STARTUP", "스타트업"),
    InterestItem("INTEREST_FINANCE", "재테크"),
    InterestItem("INTEREST_CAREER", "커리어"),
    InterestItem("INTEREST_SELFDEV", "자기계발"),
    InterestItem("INTEREST_PHOTO", "사진"),
    InterestItem("INTEREST_VIDEO", "영상"),
    InterestItem("INTEREST_FASHION", "패션"),
    InterestItem("INTEREST_BEAUTY", "뷰티"),
    InterestItem("INTEREST_LECTURE", "강좌"),
    InterestItem("INTEREST_TECH", "테크"),
    InterestItem("INTEREST_CREATE", "창작"),
    InterestItem("INTEREST_INTERIOR", "인테리어"),
    InterestItem("INTEREST_DRAMA", "드라마"),
    InterestItem("INTEREST_MOVIE", "영화"),
    InterestItem("INTEREST_EXHIBIT", "전시"),
    InterestItem("INTEREST_IDOL", "아이돌"),
    InterestItem("INTEREST_FITNESS", "헬스"),
    InterestItem("INTEREST_COOKING", "요리"),
)

@Composable
fun SignupStep4Screen(
    selectedInterests: List<String>,
    onToggleInterest: (String) -> Unit,
    isLoading: Boolean,
    statusMessage: String,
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
                SignupStep4Stage(
                    stageWidth = availableWidth,
                    selectedInterests = selectedInterests,
                    onToggleInterest = onToggleInterest,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onPrev = onPrev,
                    onNext = onNext,
                    onStatusDismiss = onStatusDismiss,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignupStep4Stage(
    stageWidth: Dp,
    selectedInterests: List<String>,
    onToggleInterest: (String) -> Unit,
    isLoading: Boolean,
    statusMessage: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStatusDismiss: () -> Unit,
) {
    val baseStageHeight = stageWidth * (SignupStep4HeightPx / SignupStep4WidthPx)
    val chipTextSize = fontScale(17f, stageWidth)
    val navTextSize = fontScale(22f, stageWidth)
    val statusTextSize = fontScale(14f, stageWidth)

    fun sx(value: Float): Dp = stageWidth * (value / SignupStep4WidthPx)
    fun sy(value: Float): Dp = baseStageHeight * (value / SignupStep4HeightPx)
    val paperContentOffsetY = sy(23f)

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

        SignupStep4ProgressHeader(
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
                .offset(x = sx(2f), y = sy(394f))
                .width(sx(149.5f))
                .height(sx(224.25f))
                .zIndex(0.1f)
                .graphicsLayer {
                    rotationZ = -13f
                },
        )

        FlowRow(
            modifier = Modifier
                .offset(x = sx(42f), y = sy(190f) - paperContentOffsetY)
                .zIndex(1f)
                .width(sx(296f)),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 4,
        ) {
            SignupInterests.forEach { item ->
                InterestChip(
                    text = item.displayText,
                    selected = item.codeId in selectedInterests,
                    textSize = chipTextSize,
                    onClick = { onToggleInterest(item.codeId) },
                )
            }
        }

        SignupStatusPopup(
            message = statusMessage,
            width = sx(285f),
            textSize = fontScale(20f, stageWidth),
            onDismiss = onStatusDismiss,
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = Color(0xFF6E4F2A),
                strokeWidth = 3.dp,
                modifier = Modifier
                    .offset(x = sx(174f), y = sy(714f) - paperContentOffsetY)
                    .zIndex(1f)
                    .size(24.dp),
            )
        }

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
private fun SignupStep4ProgressHeader(modifier: Modifier = Modifier) {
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
                        id = if (index == 3) R.drawable.active_footprint else R.drawable.deactive_footprint,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(if (index == 3) 38.dp else 34.dp),
                )
            }
        }
    }
}

@Composable
private fun InterestChip(
    text: String,
    selected: Boolean,
    textSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val backgroundColor = if (selected) Color(0xFFF8F0E4) else Color(0xFFFFFBF6)
    val borderColor = if (selected) Color(0xFFB18259) else Color(0xFFD8C0A4)

    Box(
        modifier = Modifier
            .height(44.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(2.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color(0xFF221A14),
            fontFamily = AppBodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = textSize,
        )
    }
}

@Preview(name = "Signup Step4 Preview (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Signup Step4 Preview (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Signup Step4 Preview (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun SignupStep4ScreenPreview() {
    SignupStep4Screen(
        selectedInterests = listOf("INTEREST_SING", "INTEREST_SNS", "INTEREST_READING"),
        onToggleInterest = {},
        isLoading = false,
        statusMessage = "",
        onPrev = {},
        onNext = {},
        onStatusDismiss = {},
    )
}
