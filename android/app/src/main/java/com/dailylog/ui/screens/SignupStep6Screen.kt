package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.SignupStatusPopup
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
                SignupStep6Stage(
                    stageWidth = availableWidth,
                    consentChecked = consentChecked,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onConsentToggle = onConsentToggle,
                    onPrev = onPrev,
                    onNext = onNext,
                    onStatusDismiss = onStatusDismiss,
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
    onStatusDismiss: () -> Unit,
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
            painter = painterResource(id = R.drawable.signup_composite_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        SignupStep6ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(36f))
                .width(sx(304f))
                .height(sy(80f)),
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
                .width(sx(246f))
                .height(sy(264f))
                .background(Color(0xFFE7E4E8), RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFFC9C4CB), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 16.dp),
        ) {
            Text(
                text = "개인정보 수집 및 이용 동의\n\n수집 항목: 이메일, 닉네임, 생년월일, 관심사\n\n이용 목적: 회원가입 처리, 사용자 식별, 맞춤형 서비스 제공, 알림 시간 설정 및 서비스 품질 개선\n\n보관 기간: 회원 탈퇴 시까지 보관하며, 관련 법령에 따라 보존이 필요한 경우 해당 기간 동안 별도 보관됩니다.\n\n동의하지 않을 권리가 있으며, 동의하지 않을 경우 회원가입 및 일부 서비스 이용이 제한될 수 있습니다.",
                color = Color(0xFF2B2B2B),
                fontFamily = AppBodyFamily,
                fontSize = bodySize,
                lineHeight = bodySize * 1.35f,
                modifier = Modifier.verticalScroll(rememberScrollState()),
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
