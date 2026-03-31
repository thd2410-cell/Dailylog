package com.dailylog.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.LoginPlaceholderColor
import com.dailylog.ui.components.SignupStatusColor
import com.dailylog.ui.components.SignupStatusPopup
import com.dailylog.ui.components.SignupStepNavButton
import com.dailylog.ui.components.fontScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SignupStep2WidthPx = 380f
private const val SignupStep2HeightPx = 760f

private object SignupStep2EmailBirthDateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit).take(8)
        val formatted = buildString {
            digits.forEachIndexed { index, c ->
                append(c)
                if ((index == 3 || index == 5) && index != digits.lastIndex) {
                    append('-')
                }
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = when {
                offset <= 4 -> offset
                offset <= 6 -> offset + 1
                offset <= 8 -> offset + 2
                else -> formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int = when {
                offset <= 4 -> offset
                offset <= 7 -> offset - 1
                offset <= 10 -> offset - 2
                else -> digits.length
            }.coerceIn(0, digits.length)
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
fun SignupStep2EmailVerificationScreen(
    emailValue: String,
    emailVerificationValue: String,
    birthDateValue: String,
    gender: String,
    jobValue: String,
    regionValue: String,
    isLoading: Boolean,
    isEmailSending: Boolean,
    isEmailVerified: Boolean,
    isEmailVerificationVisible: Boolean,
    emailCooldownSeconds: Int,
    statusMessage: String,
    onEmailChange: (String) -> Unit,
    onEmailVerificationChange: (String) -> Unit,
    onBirthDateChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onJobChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSendVerification: () -> Unit,
    onConfirmVerification: () -> Unit,
    onBackToHub: () -> Unit,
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
                    SignupStep2Stage(
                        stageWidth = availableWidth,
                        emailValue = emailValue,
                        emailVerificationValue = emailVerificationValue,
                        birthDateValue = birthDateValue,
                        gender = gender,
                        jobValue = jobValue,
                        regionValue = regionValue,
                        isLoading = isLoading,
                        isEmailSending = isEmailSending,
                        isEmailVerified = isEmailVerified,
                        isEmailVerificationVisible = isEmailVerificationVisible,
                        emailCooldownSeconds = emailCooldownSeconds,
                        statusMessage = statusMessage,
                        onEmailChange = { onEmailChange(it.asciiOnly()) },
                        onEmailVerificationChange = onEmailVerificationChange,
                        onBirthDateChange = onBirthDateChange,
                        onGenderChange = onGenderChange,
                        onJobChange = onJobChange,
                        onRegionChange = onRegionChange,
                        onSendVerification = onSendVerification,
                        onConfirmVerification = onConfirmVerification,
                        onBackToHub = onBackToHub,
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

private fun String.asciiOnly(): String = filter { it.code in 32..126 }

@Composable
private fun SignupStep2Stage(
    stageWidth: Dp,
    emailValue: String,
    emailVerificationValue: String,
    birthDateValue: String,
    gender: String,
    jobValue: String,
    regionValue: String,
    isLoading: Boolean,
    isEmailSending: Boolean,
    isEmailVerified: Boolean,
    isEmailVerificationVisible: Boolean,
    emailCooldownSeconds: Int,
    statusMessage: String,
    onEmailChange: (String) -> Unit,
    onEmailVerificationChange: (String) -> Unit,
    onBirthDateChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onJobChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSendVerification: () -> Unit,
    onConfirmVerification: () -> Unit,
    onBackToHub: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStatusDismiss: () -> Unit,
    scrollState: androidx.compose.foundation.ScrollState,
) {
    val coroutineScope = rememberCoroutineScope()
    val emailBringIntoViewRequester = remember { BringIntoViewRequester() }
    val verificationBringIntoViewRequester = remember { BringIntoViewRequester() }
    val birthBringIntoViewRequester = remember { BringIntoViewRequester() }
    val jobBringIntoViewRequester = remember { BringIntoViewRequester() }
    val regionBringIntoViewRequester = remember { BringIntoViewRequester() }
    val stageHeight = stageWidth * (SignupStep2HeightPx / SignupStep2WidthPx)
    val labelSize = fontScale(22f, stageWidth)
    val valueSize = fontScale(20f, stageWidth)
    val navSize = fontScale(22f, stageWidth)
    val statusSize = fontScale(14f, stageWidth)

    fun sx(value: Float): Dp = stageWidth * (value / SignupStep2WidthPx)
    fun sy(value: Float): Dp = stageHeight * (value / SignupStep2HeightPx)
    val paperContentOffsetY = sy(30f)
    val sectionShiftY = if (isEmailVerificationVisible) sy(38f) else 0.dp
    val fieldSpacing = if (isEmailVerificationVisible) sy(96f) else sy(110f)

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

        SignupStep2ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(36f))
                .width(sx(304f))
                .height(sy(80f)),
        )

        Box(
            modifier = Modifier
                .offset(x = stageWidth - sx(96f), y = sy(36f))
                .width(sx(76f))
                .height(sy(34f))
                .background(
                    color = Color(0xFFF3E3CC),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFF8E6845),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                )
                .clickable(onClick = onBackToHub),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "허브로",
                color = Color(0xFF52351C),
                fontFamily = AppBodyFamily,
                fontSize = fontScale(15f, stageWidth),
            )
        }

        EmailVerificationField(
            emailValue = emailValue,
            cooldownSeconds = emailCooldownSeconds,
            isSending = isEmailSending,
            isVerified = isEmailVerified,
            onEmailChange = onEmailChange,
            onSendVerification = onSendVerification,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(219f) - paperContentOffsetY)
                .zIndex(1f),
            inputModifier = Modifier
                .bringIntoViewRequester(emailBringIntoViewRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(80)
                            scrollState.animateScrollTo(scrollState.maxValue)
                            emailBringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            inputWidth = sx(203f),
            buttonWidth = sx(50.6f),
            labelFontSize = labelSize,
            valueFontSize = valueSize,
        )

        if (isEmailVerificationVisible) {
            VerificationCodeField(
                codeValue = emailVerificationValue,
                onCodeChange = onEmailVerificationChange,
                onConfirm = onConfirmVerification,
                modifier = Modifier
                    .offset(x = sx(48f), y = sy(310f) - paperContentOffsetY)
                    .zIndex(1f),
                inputModifier = Modifier
                    .bringIntoViewRequester(verificationBringIntoViewRequester)
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            coroutineScope.launch {
                                delay(80)
                                scrollState.animateScrollTo(scrollState.maxValue)
                                verificationBringIntoViewRequester.bringIntoView()
                            }
                        }
                    },
                inputWidth = sx(203f),
                buttonWidth = sx(50.6f),
                labelFontSize = labelSize,
                valueFontSize = valueSize,
                isVerified = isEmailVerified,
            )
        }

        BirthAndGenderField(
            birthDateValue = birthDateValue,
            gender = gender,
            onBirthDateChange = onBirthDateChange,
            onGenderChange = onGenderChange,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(329f) - paperContentOffsetY + sectionShiftY)
                .zIndex(1f),
            birthFieldModifier = Modifier
                .bringIntoViewRequester(birthBringIntoViewRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(80)
                            scrollState.animateScrollTo(scrollState.maxValue)
                            birthBringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            birthLineWidth = sx(165f),
            labelFontSize = labelSize,
            valueFontSize = valueSize,
        )

        UnderlineField(
            label = "직업",
            value = jobValue,
            onValueChange = onJobChange,
            placeholder = "직업을 입력해주세요",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(329f) - paperContentOffsetY + sectionShiftY + fieldSpacing)
                .zIndex(1f),
            fieldModifier = Modifier
                .bringIntoViewRequester(jobBringIntoViewRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(80)
                            scrollState.animateScrollTo(scrollState.maxValue)
                            jobBringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            lineWidth = sx(255f),
            labelFontSize = labelSize,
            valueFontSize = valueSize,
        )

        UnderlineField(
            label = "지역",
            value = regionValue,
            onValueChange = onRegionChange,
            placeholder = "지역을 입력해주세요",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            modifier = Modifier
                .offset(x = sx(48f), y = sy(329f) - paperContentOffsetY + sectionShiftY + (fieldSpacing * 2))
                .zIndex(1f),
            fieldModifier = Modifier
                .bringIntoViewRequester(regionBringIntoViewRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch {
                            delay(80)
                            scrollState.animateScrollTo(scrollState.maxValue)
                            regionBringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            lineWidth = sx(255f),
            labelFontSize = labelSize,
            valueFontSize = valueSize,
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
                    .offset(x = sx(174f), y = sy(703f) - paperContentOffsetY)
                    .zIndex(1f)
                    .size(sx(24f)),
            )
        }

        SignupStepNavButton(
            text = "이전",
            textSize = navSize,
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
            textSize = navSize,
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
private fun SignupStep2ProgressHeader(modifier: Modifier = Modifier) {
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
                        id = if (index == 1) R.drawable.active_footprint else R.drawable.deactive_footprint,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(if (index == 1) 38.dp else 34.dp),
                )
            }
        }
    }
}

@Composable
private fun EmailVerificationField(
    emailValue: String,
    cooldownSeconds: Int,
    isSending: Boolean,
    isVerified: Boolean,
    onEmailChange: (String) -> Unit,
    onSendVerification: () -> Unit,
    modifier: Modifier,
    inputModifier: Modifier = Modifier,
    inputWidth: Dp,
    buttonWidth: Dp,
    labelFontSize: TextUnit,
    valueFontSize: TextUnit,
) {
    Column(modifier = modifier.width(inputWidth + buttonWidth + 12.dp)) {
        Text(
            text = "이메일 *",
            color = Color(0xFF19140E),
            fontFamily = AppBodyFamily,
            fontSize = labelFontSize,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.width(inputWidth)) {
                BasicTextField(
                    value = emailValue,
                    onValueChange = onEmailChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFF19140E),
                        fontFamily = AppBodyFamily,
                        fontSize = valueFontSize,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next,
                    ),
                    cursorBrush = SolidColor(Color(0xFF19140E)),
                    modifier = inputModifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (emailValue.isBlank()) {
                                Text(
                                    text = "이메일을 입력해주세요",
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
                        .width(inputWidth)
                        .height(4.dp),
                )
            }

            InlineActionButton(
                text = when {
                    isSending -> "전송중"
                    cooldownSeconds > 0 -> "${cooldownSeconds}초"
                    isVerified -> "인증완료"
                    else -> "인증하기"
                },
                enabled = !isSending && cooldownSeconds == 0 && !isVerified,
                width = buttonWidth,
                height = 42.dp,
                fontSize = fontScale(16f, inputWidth + buttonWidth),
                onClick = onSendVerification,
            )
        }
    }
}

@Composable
private fun VerificationCodeField(
    codeValue: String,
    onCodeChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier,
    inputModifier: Modifier = Modifier,
    inputWidth: Dp,
    buttonWidth: Dp,
    labelFontSize: TextUnit,
    valueFontSize: TextUnit,
    isVerified: Boolean,
) {
    Column(modifier = modifier.width(inputWidth + buttonWidth + 12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.width(inputWidth)) {
                BasicTextField(
                    value = codeValue,
                    onValueChange = onCodeChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFF19140E),
                        fontFamily = AppBodyFamily,
                        fontSize = valueFontSize,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    cursorBrush = SolidColor(Color(0xFF19140E)),
                    modifier = inputModifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (codeValue.isBlank()) {
                                Text(
                                    text = "인증번호 6자리",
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
                        .width(inputWidth)
                        .height(4.dp),
                )
            }

            InlineActionButton(
                text = if (isVerified) "완료" else "확인",
                enabled = !isVerified,
                width = buttonWidth,
                height = 42.dp,
                fontSize = fontScale(16f, inputWidth + buttonWidth),
                onClick = onConfirm,
            )
        }
    }
}

@Composable
private fun InlineActionButton(
    text: String,
    enabled: Boolean,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(
                color = if (enabled) Color(0xFFEAD7BE) else Color(0xFFD9CBB8),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            )
            .border(
                width = 1.5.dp,
                color = Color(0xFF8E6845),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFF52351C) else Color(0xFF7A6A58),
            fontFamily = AppBodyFamily,
            fontSize = fontSize,
        )
    }
}

@Composable
private fun UnderlineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    modifier: Modifier,
    fieldModifier: Modifier = Modifier,
    lineWidth: Dp,
    labelFontSize: TextUnit,
    valueFontSize: TextUnit,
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

@Composable
private fun BirthAndGenderField(
    birthDateValue: String,
    gender: String,
    onBirthDateChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    modifier: Modifier,
    birthFieldModifier: Modifier = Modifier,
    birthLineWidth: Dp,
    labelFontSize: TextUnit,
    valueFontSize: TextUnit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.width(birthLineWidth)) {
            Text(
                text = "생년월일 *",
                color = Color(0xFF19140E),
                fontFamily = AppBodyFamily,
                fontSize = labelFontSize,
            )
            Spacer(modifier = Modifier.height(14.dp))
            BasicTextField(
                value = birthDateValue,
                onValueChange = onBirthDateChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color(0xFF19140E),
                    fontFamily = AppBodyFamily,
                    fontSize = valueFontSize,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
                visualTransformation = SignupStep2EmailBirthDateVisualTransformation,
                cursorBrush = SolidColor(Color(0xFF19140E)),
                modifier = birthFieldModifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (birthDateValue.isBlank()) {
                            Text(
                                text = "YYYY-MM-DD",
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
                    .width(birthLineWidth)
                    .height(4.dp),
            )
        }

        Column(
            modifier = Modifier.padding(top = 2.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GenderChoice(
                    label = "남",
                    selected = gender == "남",
                    onClick = { onGenderChange("남") },
                    labelFontSize = labelFontSize,
                )
                GenderChoice(
                    label = "여",
                    selected = gender == "여",
                    onClick = { onGenderChange("여") },
                    labelFontSize = labelFontSize,
                )
            }
        }
    }
}

@Composable
private fun GenderChoice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    labelFontSize: TextUnit,
) {
    Column(
        modifier = Modifier.selectable(selected = selected, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            color = Color(0xFF19140E),
            fontFamily = AppBodyFamily,
            fontSize = labelFontSize,
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = if (selected) Color(0xFFD1B39A) else Color(0xFFE8D9CA),
                    shape = androidx.compose.foundation.shape.CircleShape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Canvas(
                    modifier = Modifier
                        .requiredSize(40.dp)
                        .offset(x = 2.dp, y = (-3).dp),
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
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.18f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}
