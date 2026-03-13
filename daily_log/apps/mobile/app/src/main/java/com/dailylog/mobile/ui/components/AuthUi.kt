package com.dailylog.mobile.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailylog.mobile.R

val CormorantFamily = FontFamily(
    Font(resId = R.font.cormorant_garamond_variable, weight = FontWeight.Black),
)
val AppBodyFamily = FontFamily(
    Font(resId = R.font.memoment_kkukkukk, weight = FontWeight.Normal),
)

val LoginTextColor = Color(0xFF222831)
val LoginPlaceholderColor = Color(0xFF6A7078)
val LoginTitleColor = Color(0xFFB6957A)
val LoginButtonColor = Color(0xFFF2D4B3)
val LoginBorderColor = Color(0xFFCFB4A2)
val LoginStatusColor = Color(0xFF3A3A3A)

val SignupTextColor = Color(0xFF000000)
val SignupNavTextColor = Color(0xFFA6794D)
val SignupStatusColor = Color(0xFF6E4F2A)

fun fontScale(
    base: Float,
    screenWidth: Dp,
    referenceWidth: Float = 360f,
    minScale: Float = 0.95f,
    maxScale: Float = 1.15f,
): TextUnit {
    val scale = (screenWidth.value / referenceWidth).coerceIn(minScale, maxScale)
    return (base * scale).sp
}

val PasswordMaskTransformation = VisualTransformation { text ->
    TransformedText(
        text = androidx.compose.ui.text.AnnotatedString("●".repeat(text.text.length)),
        offsetMapping = OffsetMapping.Identity,
    )
}

@Composable
fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textSize: TextUnit,
    borderWidth: Dp,
    cornerRadius: Dp,
    modifier: Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    contentPaddingHorizontal: Dp = 10.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordMaskTransformation else VisualTransformation.None,
        textStyle = TextStyle(
            color = LoginTextColor,
            fontSize = textSize,
            fontFamily = AppBodyFamily,
        ),
        cursorBrush = SolidColor(LoginTextColor),
        modifier = modifier,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(borderWidth, LoginBorderColor, shape)
                    .padding(horizontal = contentPaddingHorizontal),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isBlank()) {
                    Text(
                        text = placeholder,
                        color = LoginPlaceholderColor,
                        fontSize = textSize,
                        fontFamily = AppBodyFamily,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
fun AuthActionButton(
    text: String,
    textSize: TextUnit,
    enabled: Boolean,
    borderWidth: Dp,
    cornerRadius: Dp,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(LoginButtonColor)
            .border(borderWidth, LoginBorderColor, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = LoginTextColor,
            fontSize = textSize,
            fontFamily = AppBodyFamily,
        )
    }
}

@Composable
fun SignupUnderlineInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textSize: TextUnit,
    modifier: Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    Column(modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = SignupTextColor,
                fontFamily = AppBodyFamily,
                fontSize = textSize,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword) PasswordMaskTransformation else VisualTransformation.None,
            cursorBrush = SolidColor(SignupTextColor),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            color = SignupTextColor,
                            fontFamily = AppBodyFamily,
                            fontSize = textSize,
                        )
                    }
                    inner()
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Image(
            painter = painterResource(id = R.drawable.signup1_line),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
        )
    }
}

@Composable
fun SignupStepNavButton(
    text: String,
    textSize: TextUnit,
    isLoading: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val backgroundRes = if ("이전" in text) {
        R.drawable.wood_left
    } else {
        R.drawable.wood_right
    }
    val textPadding = if ("이전" in text) {
        Modifier
            .padding(start = 30.dp, end = 18.dp)
            .offset(x = (-4).dp, y = (-2).dp)
    } else {
        Modifier
            .padding(start = 20.dp, end = 28.dp)
            .offset(x = (-4).dp, y = (-2).dp)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(48.dp))
            .clickable(enabled = !isLoading, onClick = onClick),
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
            color = SignupNavTextColor,
            fontFamily = AppBodyFamily,
            fontSize = textSize,
            modifier = textPadding,
        )
    }
}

@Composable
fun SignupLabeledInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    textSize: TextUnit,
    placeholder: String = "",
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = LoginTextColor,
            fontFamily = AppBodyFamily,
            fontSize = textSize,
        )
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = LoginTextColor,
                fontFamily = AppBodyFamily,
                fontSize = textSize,
            ),
            cursorBrush = SolidColor(LoginTextColor),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(Color(0xFFD9D9D9), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank() && placeholder.isNotBlank()) {
                        Text(
                            text = placeholder,
                            color = Color.Black,
                            fontFamily = AppBodyFamily,
                            fontSize = textSize,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
fun Signup2GenderOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    textSize: TextUnit,
) {
    Box(
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                color = LoginTextColor,
                fontFamily = AppBodyFamily,
                fontSize = textSize,
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) Color(0xFF0A7AFF) else Color.Transparent)
                    .border(1.dp, Color(0xFFAEAEB2), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontFamily = AppBodyFamily,
                    )
                }
            }
        }
    }
}
