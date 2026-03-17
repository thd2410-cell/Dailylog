package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.dailylog.ui.components.SignupStepNavButton
import com.dailylog.ui.components.fontScale

private const val SignupStep6WidthPx = 380f
private const val SignupStep6HeightPx = 760f

@Composable
fun SignupStep6Screen(
    consentChecked: Boolean,
    isLoading: Boolean,
    statusMessage: String,
    onConsentToggle: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE0B183)),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                SignupStep6Stage(
                    stageWidth = maxWidth,
                    consentChecked = consentChecked,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onConsentToggle = onConsentToggle,
                    onPrev = onPrev,
                    onNext = onNext,
                )
            }
        }
    }
}

@Composable
private fun SignupStep6Stage(
    stageWidth: Dp,
    consentChecked: Boolean,
    isLoading: Boolean,
    statusMessage: String,
    onConsentToggle: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val stageHeight = stageWidth * (SignupStep6HeightPx / SignupStep6WidthPx)
    val titleSize = fontScale(20f, stageWidth)
    val bodySize = fontScale(15f, stageWidth)
    val navTextSize = fontScale(22f, stageWidth)

    fun sx(value: Float): Dp = stageWidth * (value / SignupStep6WidthPx)
    fun sy(value: Float): Dp = stageHeight * (value / SignupStep6HeightPx)

    val paperContentOffsetX = sx(19f)
    val paperContentOffsetY = sy(76f)

    Box(
        modifier = Modifier
            .width(stageWidth)
            .height(stageHeight),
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

        SignupStep6ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(18f))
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
                .offset(x = sx(-6f), y = sy(392f))
                .width(sx(149.5f))
                .height(sx(224.25f))
                .zIndex(0.1f)
                .graphicsLayer {
                    rotationZ = -12f
                },
        )

        Text(
            text = "개인정보 수집 동의",
            color = Color(0xFF2C231B),
            fontFamily = AppBodyFamily,
            fontSize = titleSize,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
                .offset(x = sx(34f) + paperContentOffsetX, y = sy(150f) + paperContentOffsetY)
                .zIndex(1f)
                .width(sx(190f)),
        )

        Box(
            modifier = Modifier
                .offset(x = sx(244f) + paperContentOffsetX, y = sy(145f) + paperContentOffsetY)
                .zIndex(1f)
                .size(sx(30f))
                .background(
                    color = if (consentChecked) Color(0xFFD1B39A) else Color(0xFFE8D9CA),
                    shape = CircleShape,
                )
                .clickable(onClick = onConsentToggle),
            contentAlignment = Alignment.Center,
        ) {
            if (consentChecked) {
                Canvas(
                    modifier = Modifier
                        .size(sx(20f))
                        .offset(x = 1.dp, y = (-2).dp),
                ) {
                    val stroke = size.minDimension * 0.16f
                    drawLine(
                        color = Color.Black,
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.54f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.82f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.Black,
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.40f, size.height * 0.82f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.20f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(x = sx(48f) + paperContentOffsetX, y = sy(192f) + paperContentOffsetY)
                .zIndex(1f)
                .width(sx(236f))
                .height(sy(198f))
                .background(Color(0xFFD9D9D9), RoundedCornerShape(6.dp))
                .border(1.dp, Color(0xFFB8B8B8), RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Text(
                text = "개인정보 수집 및 이용에 동의합니다.\n\n수집 항목: 이메일, 이름, 생년월일, 관심사\n이용 목적: 회원가입 및 맞춤형 서비스 제공\n보관 기간: 회원 탈퇴 시까지",
                color = Color(0xFF2B2B2B),
                fontFamily = AppBodyFamily,
                fontSize = bodySize,
                lineHeight = bodySize * 1.35f,
            )
        }

        if (statusMessage.isNotBlank()) {
            Text(
                text = statusMessage,
                color = Color(0xFF6E4F2A),
                fontFamily = AppBodyFamily,
                fontSize = fontScale(14f, stageWidth),
                modifier = Modifier
                    .offset(x = sx(48f) + paperContentOffsetX, y = sy(410f) + paperContentOffsetY)
                    .zIndex(1f)
                    .width(sx(236f)),
            )
        }

        SignupStepNavButton(
            text = "이전",
            textSize = navTextSize,
            isLoading = isLoading,
            modifier = Modifier
                .offset(x = sx(11f) + paperContentOffsetX, y = sy(714f))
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
                .offset(x = sx(211f) + paperContentOffsetX, y = sy(714f))
                .zIndex(1f)
                .width(sx(118f))
                .height(56.dp),
            onClick = onNext,
        )
    }
}

@Composable
private fun SignupStep6ProgressHeader(modifier: Modifier = Modifier) {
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
                        id = if (index == 5) R.drawable.active_footprint else R.drawable.deactive_footprint,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(if (index == 5) 38.dp else 34.dp),
                )
            }
        }
    }
}

@Preview(name = "Signup Step6 Preview (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Signup Step6 Preview (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Signup Step6 Preview (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun SignupStep6ScreenPreview() {
    SignupStep6Screen(
        consentChecked = false,
        isLoading = false,
        statusMessage = "",
        onConsentToggle = {},
        onPrev = {},
        onNext = {},
    )
}
