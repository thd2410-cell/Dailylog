package com.dailylog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.CormorantFamily
import com.dailylog.ui.components.AuthActionButton
import com.dailylog.ui.components.AuthInputField
import com.dailylog.ui.components.fontScale
import com.dailylog.ui.components.LoginStatusColor
import com.dailylog.ui.components.LoginTextColor
import com.dailylog.ui.components.LoginTitleColor

private const val figmaLoginCanvasWidth = 617f
private const val figmaLoginCanvasHeight = 926f

@Composable
fun LoginScreen(
    idValue: String,
    passwordValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onGoSignup: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / figmaLoginCanvasWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / figmaLoginCanvasHeight)).dp
        fun ssp(px: Float, minSp: Float, maxSp: Float = px): TextUnit {
            return fontScale(
                base = px,
                screenWidth = maxWidth,
                referenceWidth = figmaLoginCanvasWidth,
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

        Image(
            painter = painterResource(id = R.drawable.login_background2),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(20f), y = sy(18f))
                .width(sx(580f))
                .height(sy(680f)),
        )

        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Image(
                painter = painterResource(id = R.drawable.rug),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = sx(30f), y = -sy(70f))
                    .width(sx(564f))
                    .height(sy(174f)),
            )

            Image(
                painter = painterResource(id = R.drawable.circular_sofa),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = -sx(40f), y = -sy(140f))
                    .width(sx(248f))
                    .height(sy(132f)),
            )

            Image(
                painter = painterResource(id = R.drawable.flowerpot),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = sx(46f), y = -sy(150f))
                    .width(sx(54f))
                    .height(sy(72f)),
            )

            Image(
                painter = painterResource(id = R.drawable.cat),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = sx(140f), y = -sy(115f))
                    .width(sx(158f))
                    .height(sy(202f)),
            )

            Image(
                painter = painterResource(id = R.drawable.wood_table),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = sx(314f), y = -sy(120f))
                    .width(sx(175f))
                    .height(sy(102f)),
            )

            Image(
                painter = painterResource(id = R.drawable.diary),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = sx(333f), y = -sy(162f))
                    .width(sx(123.2f))
                    .height(sy(58.8f)),
            )
        }

        Text(
            text = "Daily Log",
            color = LoginTitleColor,
            fontFamily = CormorantFamily,
            fontWeight = FontWeight.Black,
            fontSize = ssp(80f, 44f, 86f),
            style = TextStyle(
                shadow = Shadow(
                    color = LoginTitleColor.copy(alpha = 0.4f),
                    offset = Offset(1.5f, 1.5f),
                    blurRadius = 0.5f,
                ),
            ),
            modifier = Modifier.offset(x = sx(156f), y = sy(94f)),
        )

        Text(
            text = "대화로 작성하는 일기",
            color = Color.Black,
            fontFamily = AppBodyFamily,
            fontSize = ssp(32f, 20f, 34f),
            modifier = Modifier.offset(x = sx(168f), y = sy(165f)),
        )

        AuthInputField(
            value = idValue,
            onValueChange = onIdChange,
            placeholder = "ID",
            textSize = ssp(24f, 19.2f, 26.4f),
            borderWidth = sx(4f).coerceAtLeast(2.dp),
            cornerRadius = sx(9f),
            keyboardType = KeyboardType.Email,
            contentPaddingHorizontal = sx(14f).coerceAtLeast(10.dp),
            modifier = Modifier
                .zIndex(1f)
                .offset(x = sx(72f), y = sy(232f))
                .width(sx(450f))
                .height(sy(61f).coerceAtLeast(48.dp)),
        )

        Row(
            modifier = Modifier
                .zIndex(1f)
                .offset(x = sx(72f), y = sy(305f))
                .width(sx(450f)),
            horizontalArrangement = Arrangement.spacedBy(sx(10f)),
        ) {
            AuthInputField(
                value = passwordValue,
                onValueChange = onPasswordChange,
                placeholder = "비밀번호",
                isPassword = true,
                textSize = ssp(24f, 19.2f, 26.4f),
                borderWidth = sx(4f).coerceAtLeast(2.dp),
                cornerRadius = sx(9f),
                keyboardType = KeyboardType.Password,
                contentPaddingHorizontal = sx(12f).coerceAtLeast(10.dp),
                modifier = Modifier
                    .width(sx(322f))
                    .height(sy(61f).coerceAtLeast(48.dp)),
            )

            AuthActionButton(
                text = "로그인",
                textSize = ssp(24f, 19.2f, 26.4f),
                enabled = !isLoading,
                borderWidth = sx(4f).coerceAtLeast(2.dp),
                cornerRadius = sx(9f),
                modifier = Modifier
                    .width(sx(118f).coerceAtLeast(86.dp))
                    .height(sy(61f).coerceAtLeast(48.dp)),
                onClick = onLogin,
            )
        }

        Row(
            modifier = Modifier
                .zIndex(1f)
                .offset(x = sx(72f), y = sy(375f))
                .width(sx(450f)),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AuthActionButton(
                text = "비밀번호 찾기",
                textSize = ssp(18.7f, 14.3f, 19.8f),
                enabled = !isLoading,
                borderWidth = sx(4f).coerceAtLeast(2.dp),
                cornerRadius = sx(9f),
                modifier = Modifier
                    .width(sx(126.72f).coerceAtLeast(99.dp))
                    .height(sy(49.28f).coerceAtLeast(38.5.dp)),
                onClick = onForgotPassword,
            )

            AuthActionButton(
                text = "회원가입",
                textSize = ssp(18.7f, 14.3f, 19.8f),
                enabled = !isLoading,
                borderWidth = sx(4f).coerceAtLeast(2.dp),
                cornerRadius = sx(9f),
                modifier = Modifier
                    .width(sx(103.84f).coerceAtLeast(81.4.dp))
                    .height(sy(40.48f).coerceAtLeast(38.5.dp)),
                onClick = onGoSignup,
            )
        }

        if (statusMessage.isNotBlank() && statusMessage != "준비 완료") {
            Text(
                text = statusMessage,
                color = LoginStatusColor,
                fontFamily = AppBodyFamily,
                fontSize = ssp(14f, 12f, 15f),
                modifier = Modifier
                    .offset(x = sx(101f), y = sy(520f))
                    .width(sx(388f)),
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = LoginTextColor,
                strokeWidth = sx(3f).coerceAtLeast(2.dp),
                modifier = Modifier
                    .offset(x = sx(530f), y = sy(520f))
                    .size(sx(24f).coerceAtLeast(20.dp)),
            )
        }
    }
}

private data class LoginPreviewState(
    val loading: Boolean,
    val message: String,
)

private class LoginPreviewProvider : CollectionPreviewParameterProvider<LoginPreviewState>(
    listOf(
        LoginPreviewState(loading = false, message = "준비 완료"),
        LoginPreviewState(loading = true, message = "로그인 중입니다."),
    ),
)

@Composable
private fun LoginScreenPreviewFallback(state: LoginPreviewState) {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2E2CE))
                .padding(24.dp),
        ) {
            Text(text = "Daily Log", style = MaterialTheme.typography.headlineLarge)
            Text(text = "ID / PASSWORD 입력", modifier = Modifier.padding(top = 12.dp))
            Text(text = state.message, modifier = Modifier.padding(top = 16.dp))
            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 20.dp))
            }
        }
    }
}

@Preview(
    name = "Login Screen Preview Fallback (19.5:9)",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,dpi=560",
)
@Preview(
    name = "Login Screen Preview Fallback (20:9)",
    showBackground = true,
    device = "spec:width=412dp,height=915dp,dpi=420",
)
@Preview(
    name = "Login Screen Preview Fallback (360x780)",
    showBackground = true,
    device = "spec:width=360dp,height=780dp,dpi=420",
)
@Composable
private fun LoginScreenPreview(
    @PreviewParameter(LoginPreviewProvider::class) state: LoginPreviewState,
) {
    LoginScreenPreviewFallback(state)
}

@Preview(
    name = "Login Screen Preview Actual (19.5:9)",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,dpi=560",
)
@Preview(
    name = "Login Screen Preview Actual (20:9)",
    showBackground = true,
    device = "spec:width=412dp,height=915dp,dpi=420",
)
@Preview(
    name = "Login Screen Preview Actual (360x780)",
    showBackground = true,
    device = "spec:width=360dp,height=780dp,dpi=420",
)
@Composable
private fun LoginScreenActualPreview() {
    MaterialTheme {
        LoginScreen(
            idValue = "",
            passwordValue = "",
            isLoading = false,
            statusMessage = "준비 완료",
            onIdChange = {},
            onPasswordChange = {},
            onLogin = {},
            onGoSignup = {},
            onForgotPassword = {},
        )
    }
}

