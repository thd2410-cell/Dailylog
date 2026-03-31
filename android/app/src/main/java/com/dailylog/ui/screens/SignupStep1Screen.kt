package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.fontScale
import com.dailylog.ui.components.LoginPlaceholderColor
import com.dailylog.ui.components.PasswordMaskTransformation
import com.dailylog.ui.components.SignupStatusColor
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.SignupStepNavButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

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
    onStatusDismiss: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val imeVisible = WindowInsets.isImeVisible
    LaunchedEffect(imeVisible) {
        if (!imeVisible) {
            scrollState.animateScrollTo(0)
        }
    }
    MaterialTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Image(
                painter = painterResource(id = R.drawable.wood_table_background),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(state = scrollState, enabled = false),
                horizontalAlignment = Alignment.CenterHorizontally,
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
                        onStatusDismiss = onStatusDismiss,
                        scrollState = scrollState,
                    )
                }
                Spacer(modifier = Modifier.height(260.dp))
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
    onStatusDismiss: () -> Unit,
    scrollState: androidx.compose.foundation.ScrollState,
) {
    val coroutineScope = rememberCoroutineScope()
    val nicknameBringIntoViewRequester = remember { BringIntoViewRequester() }
    val stageHeight = stageWidth * (StageHeightPx / StageWidthPx)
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
            painter = painterResource(id = R.drawable.signup_composite_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(36f))
                .width(sx(304f))
                .height(sy(80f)),
        )

        FieldBlock(
            label = "ID",
            value = idValue,
            onValueChange = { onIdChange(it.asciiOnly()) },
            placeholder = "ID를 입력해주세요",
            keyboardType = KeyboardType.Ascii,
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
            onValueChange = { onPasswordChange(it.asciiOnly()) },
            placeholder = "비밀번호를 입력해주세요",
            keyboardType = KeyboardType.Ascii,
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
            onValueChange = { onPasswordConfirmChange(it.asciiOnly()) },
            placeholder = "비밀번호를 다시 입력해주세요",
            keyboardType = KeyboardType.Ascii,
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
            label = "닉네임",
            value = nameValue,
            onValueChange = onNameChange,
            placeholder = "닉네임을 입력해주세요",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(545f) - paperContentOffsetY)
                .bringIntoViewRequester(nicknameBringIntoViewRequester)
                .zIndex(1f),
            lineWidth = sx(255f),
            labelFontSize = fieldLabelSize,
            valueFontSize = fieldValueSize,
            fieldModifier = Modifier.onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        delay(80)
                        scrollState.animateScrollTo(scrollState.maxValue)
                        nicknameBringIntoViewRequester.bringIntoView()
                    }
                }
            },
        )

        SignupStatusPopup(
            message = statusMessage,
            width = sx(285f),
            textSize = fontScale(20f, stageWidth),
            textColor = SignupStatusColor,
            onDismiss = onStatusDismiss,
        )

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
    fieldModifier: Modifier = Modifier,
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
            modifier = fieldModifier.fillMaxWidth(),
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

private fun String.asciiOnly(): String = filter { it.code in 32..126 }
