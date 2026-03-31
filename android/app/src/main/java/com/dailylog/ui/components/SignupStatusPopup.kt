package com.dailylog.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import com.dailylog.R

@Composable
fun SignupStatusPopup(
    message: String,
    width: Dp,
    textSize: TextUnit,
    textColor: Color = Color(0xFF6E4F2A),
    onDismiss: () -> Unit = {},
) {
    if (message.isBlank()) return

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val maxPopupWidth = configuration.screenWidthDp.dp * 0.86f
    val textStyle = remember(textColor, textSize) {
        TextStyle(
            color = textColor,
            fontFamily = AppBodyFamily,
            fontSize = textSize,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
    }
    val maxTextWidth = with(density) { (maxPopupWidth * 0.72f).roundToPx() }
    val measuredText = remember(message, textStyle, maxTextWidth) {
        textMeasurer.measure(
            text = message,
            style = textStyle,
            constraints = Constraints(maxWidth = maxTextWidth),
        )
    }
    val popupWidth = with(density) {
        maxOf(
            width,
            (measuredText.size.width.toDp() * 1.2f) + 40.dp,
        ).coerceAtMost(maxPopupWidth)
    }
    val popupHeight = with(density) {
        maxOf(
            112.dp,
            (measuredText.size.height.toDp() * 1.2f) + 32.dp,
        )
    }

    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3000)
        if (message.isNotBlank()) {
            onDismiss()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .widthIn(max = maxPopupWidth)
                .width(popupWidth)
                .heightIn(min = popupHeight)
                .zIndex(3f)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_schedule_card),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.matchParentSize(),
            )
            Text(
                text = message,
                color = textColor,
                fontFamily = AppBodyFamily,
                fontSize = textSize,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(popupWidth * 0.78f),
            )
        }
    }
}
