package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.AuthActionButton
import com.dailylog.ui.components.AuthInputField
import com.dailylog.ui.components.CormorantFamily
import com.dailylog.ui.components.fontScale
import com.dailylog.ui.components.LoginStatusColor
import com.dailylog.ui.components.LoginTitleColor
import com.dailylog.ui.components.SignupStatusPopup
import androidx.compose.ui.geometry.Offset

private const val figmaForgotCanvasWidth = 617f
private const val figmaForgotCanvasHeight = 926f

@Composable
fun ForgotPasswordScreen(
    emailValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val availableWidth = this.maxWidth
        val availableHeight = this.maxHeight
        fun sx(px: Float): Dp = (availableWidth.value * (px / figmaForgotCanvasWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / figmaForgotCanvasHeight)).dp
        fun ssp(px: Float, minSp: Float, maxSp: Float = px): TextUnit {
            return fontScale(
                base = px,
                screenWidth = availableWidth,
                referenceWidth = figmaForgotCanvasWidth,
                minScale = minSp / px,
                maxScale = maxSp / px,
            )
        }

        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x88FFF9F1)),
        )

        Image(
            painter = painterResource(id = R.drawable.login_background2),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(20f), y = sy(36f))
                .width(sx(580f))
                .height(sy(680f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sx(72f), vertical = sy(92f)),
            verticalArrangement = Arrangement.Top,
        ) {
            BackGlowIcon(
                enabled = !isLoading,
                modifier = Modifier
                    .size(sx(122f).coerceAtLeast(88.dp))
                    .padding(start = 4.dp),
                onClick = onBack,
            )

            Text(
                text = "Daily Log",
                color = LoginTitleColor,
                fontFamily = CormorantFamily,
                fontWeight = FontWeight.Black,
                fontSize = ssp(88.8f, 48f, 98.4f),
                style = TextStyle(
                    shadow = Shadow(
                        color = LoginTitleColor.copy(alpha = 0.35f),
                        offset = Offset(1.5f, 1.5f),
                        blurRadius = 0.5f,
                    ),
                ),
                modifier = Modifier.padding(top = sy(8f)),
            )

            Text(
                text = "비밀번호 찾기",
                color = Color.Black,
                fontFamily = AppBodyFamily,
                fontSize = ssp(36f, 24f, 40.8f),
                modifier = Modifier.padding(top = sy(18f)),
            )

            Text(
                text = "가입한 이메일을 입력하면 임시 안내 문구를 보여줍니다.",
                color = Color.Black,
                fontFamily = AppBodyFamily,
                fontSize = ssp(21.6f, 16.8f, 24f),
                modifier = Modifier.padding(top = sy(18f)),
            )

            AuthInputField(
                value = emailValue,
                onValueChange = onEmailChange,
                placeholder = "EMAIL",
                textSize = ssp(24f, 19.2f, 26.4f),
                borderWidth = sx(4f).coerceAtLeast(2.dp),
                cornerRadius = sx(9f),
                keyboardType = KeyboardType.Email,
                contentPaddingHorizontal = sx(14f).coerceAtLeast(10.dp),
                modifier = Modifier
                    .zIndex(1f)
                    .padding(top = sy(54f))
                    .width(sx(450f))
                    .height(sy(61f).coerceAtLeast(48.dp)),
            )

            if (statusMessage.isNotBlank() && statusMessage != "준비 완료") {
                SignupStatusPopup(
                    message = statusMessage,
                    width = sx(300f),
                    textSize = ssp(20f, 18f, 21f),
                    textColor = LoginStatusColor,
                )
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(top = sy(18f))
                        .size(28.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = sy(34f)),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuthActionButton(
                    text = "새 비밀번호 보내기",
                    textSize = ssp(21.6f, 18f, 24f),
                    enabled = !isLoading,
                    borderWidth = sx(4f).coerceAtLeast(2.dp),
                    cornerRadius = sx(9f),
                    modifier = Modifier
                        .width(sx(258f).coerceAtLeast(180.dp))
                        .height(sy(56f).coerceAtLeast(46.dp)),
                    onClick = onSubmit,
                )
            }
        }
    }
}

@Composable
private fun BackGlowIcon(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = R.drawable.back_icon1),
        contentDescription = "뒤로가기",
        contentScale = ContentScale.Fit,
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
    )
}

@Preview(
    name = "Forgot Password Preview Actual (19.5:9)",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,dpi=560",
)
@Preview(
    name = "Forgot Password Preview Actual (20:9)",
    showBackground = true,
    device = "spec:width=412dp,height=915dp,dpi=420",
)
@Preview(
    name = "Forgot Password Preview Actual (360x780)",
    showBackground = true,
    device = "spec:width=360dp,height=780dp,dpi=420",
)
@Composable
private fun ForgotPasswordScreenActualPreview() {
    MaterialTheme {
        ForgotPasswordScreen(
            emailValue = "",
            isLoading = false,
            statusMessage = "아직 구현되지 않았습니다.",
            onEmailChange = {},
            onSubmit = {},
            onBack = {},
        )
    }
}

