package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.fontScale
import com.dailylog.ui.components.LoginPlaceholderColor
import com.dailylog.ui.components.PasswordMaskTransformation
import com.dailylog.ui.components.SignupStatusColor
import com.dailylog.ui.components.SignupStepNavButton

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
    val statusFontSize = fontScale(14f, stageWidth)
    val statusLineHeight = fontScale(17f, stageWidth)
    val navTextSize = fontScale(22f, stageWidth)
    val fieldLabelSize = fontScale(22f, stageWidth)
    val fieldValueSize = fontScale(20f, stageWidth)

    fun sx(value: Float): Dp = stageWidth * (value / StageWidthPx)
    fun sy(value: Float): Dp = stageHeight * (value / StageHeightPx)
    val paperContentOffsetY = sy(30f)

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

        ProgressHeader(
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
                .offset(x = 0.dp, y = sy(90f))
                .width(stageWidth)
                .height(sy(590f))
                .zIndex(0f),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_pencil),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(8f), y = sy(388f) - paperContentOffsetY)
                .width(sx(149.5f))
                .height(sx(224.25f))
                .zIndex(0.1f)
                .graphicsLayer {
                    rotationZ = -12f
                },
        )

        FieldBlock(
            label = "ID",
            value = idValue,
            onValueChange = onIdChange,
            placeholder = "ID를 입력해주세요",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(217f) - paperContentOffsetY)
                .zIndex(1f),
            lineWidth = sx(255f),
            labelFontSize = fieldLabelSize,
            valueFontSize = fieldValueSize,
        )

        FieldBlock(
            label = "비밀번호",
            value = passwordValue,
            onValueChange = onPasswordChange,
            placeholder = "비밀번호를 입력해주세요",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(326f) - paperContentOffsetY)
                .zIndex(1f),
            lineWidth = sx(255f),
            labelFontSize = fieldLabelSize,
            valueFontSize = fieldValueSize,
            isPassword = true,
        )

        FieldBlock(
            label = "비밀번호 확인",
            value = passwordConfirmValue,
            onValueChange = onPasswordConfirmChange,
            placeholder = "비밀번호를 다시 입력해주세요",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(436f) - paperContentOffsetY)
                .zIndex(1f),
            lineWidth = sx(255f),
            labelFontSize = fieldLabelSize,
            valueFontSize = fieldValueSize,
            isPassword = true,
        )

        FieldBlock(
            label = "이름",
            value = nameValue,
            onValueChange = onNameChange,
            placeholder = "이름을 입력해주세요",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(545f) - paperContentOffsetY)
                .zIndex(1f),
            lineWidth = sx(255f),
            labelFontSize = fieldLabelSize,
            valueFontSize = fieldValueSize,
        )

        if (statusMessage.isNotBlank()) {
            Text(
                text = statusMessage,
                color = SignupStatusColor,
                fontFamily = AppBodyFamily,
                fontSize = statusFontSize,
                lineHeight = statusLineHeight,
                modifier = Modifier
                    .offset(x = sx(48f), y = sy(618f) - paperContentOffsetY)
                    .zIndex(1f)
                    .width(sx(255f)),
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = SignupStatusColor,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .offset(x = sx(174f), y = sy(672f) - paperContentOffsetY)
                    .zIndex(1f)
                    .size(sx(24f)),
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
                .height(sy(52f)),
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
                .height(sy(52f)),
            onClick = onNext,
        )
    }
}

@Composable
private fun ProgressPawRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.active_footprint),
            contentDescription = null,
            modifier = Modifier.size(38.dp),
        )
        repeat(5) {
            Image(
                painter = painterResource(id = R.drawable.deactive_footprint),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

@Composable
private fun ProgressHeader(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.signup1_progress_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        ProgressPawRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp),
        )
    }
}

@Composable
private fun FieldBlock(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    modifier: Modifier,
    lineWidth: Dp,
    labelFontSize: androidx.compose.ui.unit.TextUnit,
    valueFontSize: androidx.compose.ui.unit.TextUnit,
    isPassword: Boolean = false,
) {
    Column(modifier = modifier.width(lineWidth)) {
        Text(
            text = label,
            color = Color(0xFF19140E),
            fontFamily = AppBodyFamily,
            fontSize = labelFontSize,
        )
        Spacer(modifier = Modifier.height(14.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color(0xFF19140E),
                fontFamily = AppBodyFamily,
                fontSize = valueFontSize,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            visualTransformation = if (isPassword) PasswordMaskTransformation else VisualTransformation.None,
            cursorBrush = SolidColor(Color(0xFF19140E)),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            color = LoginPlaceholderColor.copy(alpha = 0.8f),
                            fontFamily = AppBodyFamily,
                            fontSize = valueFontSize,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Image(
            painter = painterResource(id = R.drawable.signup1_line),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .width(lineWidth)
                .height(4.dp),
        )
    }
}

@Preview(
    name = "Signup Step1 Preview (19.5:9)",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,dpi=560",
)
@Preview(
    name = "Signup Step1 Preview (20:9)",
    showBackground = true,
    device = "spec:width=412dp,height=915dp,dpi=420",
)
@Preview(
    name = "Signup Step1 Preview (360x780)",
    showBackground = true,
    device = "spec:width=360dp,height=780dp,dpi=420",
)
@Composable
private fun SignupStep1ScreenPreview() {
    SignupStep1Screen(
        idValue = "",
        passwordValue = "",
        passwordConfirmValue = "",
        nameValue = "",
        isLoading = false,
        statusMessage = "",
        onIdChange = {},
        onPasswordChange = {},
        onPasswordConfirmChange = {},
        onNameChange = {},
        onPrev = {},
        onNext = {},
    )
}
