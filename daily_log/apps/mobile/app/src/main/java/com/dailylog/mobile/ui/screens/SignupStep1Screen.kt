package com.dailylog.mobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailylog.mobile.R
import com.dailylog.mobile.ui.components.AppBodyFamily
import com.dailylog.mobile.ui.components.SignupStatusColor

private const val StageWidthPx = 380f
private const val StageHeightPx = 760f

@Composable
fun SignupStep1Screen(
    idValue: String,
    passwordValue: String,
    passwordConfirmValue: String,
    nameValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE0B183))
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val availableWidth = this.maxWidth
                SignupStep1Stage(
                    stageWidth = availableWidth,
                    idValue = idValue,
                    passwordValue = passwordValue,
                    passwordConfirmValue = passwordConfirmValue,
                    nameValue = nameValue,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = onIdChange,
                    onPasswordChange = onPasswordChange,
                    onPasswordConfirmChange = onPasswordConfirmChange,
                    onNameChange = onNameChange,
                    onPrev = onPrev,
                    onNext = onNext,
                )
            }
        }
    }
}

@Composable
private fun SignupStep1Stage(
    stageWidth: Dp,
    idValue: String,
    passwordValue: String,
    passwordConfirmValue: String,
    nameValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val stageHeight = stageWidth * (StageHeightPx / StageWidthPx)

    fun sx(value: Float): Dp = stageWidth * (value / StageWidthPx)
    fun sy(value: Float): Dp = stageHeight * (value / StageHeightPx)

    Box(
        modifier = Modifier
            .width(stageWidth)
            .height(stageHeight),
    ) {
        Image(
            painter = painterResource(id = R.drawable.signup1_bg_table),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_progress_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(32f), y = sy(14f))
                .width(sx(292f))
                .height(sy(73f)),
        )

        ProgressPawRow(
            modifier = Modifier
                .offset(x = sx(42f), y = sy(18f))
                .width(sx(256f))
                .height(sy(38f)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_page_sheet),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = 0.dp, y = sy(58f))
                .width(stageWidth)
                .height(sy(590f)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_pencil),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(18f), y = sy(342f))
                .width(sx(35f))
                .height(sy(220f)),
        )

        FieldBlock(
            label = "ID",
            value = idValue,
            onValueChange = onIdChange,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            modifier = Modifier.offset(x = sx(48f), y = sy(147f)),
            lineWidth = sx(255f),
        )

        FieldBlock(
            label = "비밀번호",
            value = passwordValue,
            onValueChange = onPasswordChange,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            modifier = Modifier.offset(x = sx(48f), y = sy(256f)),
            lineWidth = sx(255f),
            isPassword = true,
        )

        FieldBlock(
            label = "비밀번호 확인",
            value = passwordConfirmValue,
            onValueChange = onPasswordConfirmChange,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            modifier = Modifier.offset(x = sx(48f), y = sy(366f)),
            lineWidth = sx(255f),
            isPassword = true,
        )

        FieldBlock(
            label = "이름",
            value = nameValue,
            onValueChange = onNameChange,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            modifier = Modifier.offset(x = sx(48f), y = sy(475f)),
            lineWidth = sx(255f),
        )

        if (statusMessage.isNotBlank()) {
            Text(
                text = statusMessage,
                color = SignupStatusColor,
                fontFamily = AppBodyFamily,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                modifier = Modifier
                    .offset(x = sx(48f), y = sy(548f))
                    .width(sx(255f)),
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = SignupStatusColor,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .offset(x = sx(174f), y = sy(602f))
                    .size(sx(24f)),
            )
        }

        NavButton(
            text = "이전",
            backgroundRes = R.drawable.signup2_prev,
            modifier = Modifier
                .offset(x = sx(13f), y = sy(687f))
                .width(sx(118f))
                .height(sy(52f)),
            enabled = !isLoading,
            onClick = onPrev,
        )

        NavButton(
            text = "다음",
            backgroundRes = R.drawable.signup2_next,
            modifier = Modifier
                .offset(x = sx(190f), y = sy(687f))
                .width(sx(118f))
                .height(sy(52f)),
            enabled = !isLoading,
            onClick = onNext,
        )
    }
}

@Composable
private fun ProgressPawRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.signup1_paw),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        repeat(4) {
            Image(
                painter = painterResource(id = R.drawable.deactive_footprint),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            if (it != 3) {
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}

@Composable
private fun FieldBlock(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    modifier: Modifier,
    lineWidth: Dp,
    isPassword: Boolean = false,
) {
    Column(modifier = modifier.width(lineWidth)) {
        Text(
            text = label,
            color = Color(0xFF19140E),
            fontFamily = AppBodyFamily,
            fontSize = 22.sp,
        )
        Spacer(modifier = Modifier.height(14.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color(0xFF19140E),
                fontFamily = AppBodyFamily,
                fontSize = 20.sp,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(Color(0xFF19140E)),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(lineWidth)
                .height(4.dp)
                .background(Color(0xFF18110C)),
        )
    }
}

@Composable
private fun NavButton(
    text: String,
    backgroundRes: Int,
    modifier: Modifier,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier.clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Text(
            text = text,
            color = Color(0xFF9D6A3E),
            fontFamily = AppBodyFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}
