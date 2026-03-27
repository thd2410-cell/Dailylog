package com.dailylog.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
    textSize: androidx.compose.ui.unit.TextUnit,
    textColor: Color = Color(0xFF6E4F2A),
    onDismiss: () -> Unit = {},
) {
    if (message.isBlank()) return

    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3000)
        if (message.isNotBlank()) {
            onDismiss()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(width)
                .heightIn(min = 112.dp)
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
                modifier = Modifier.padding(horizontal = width * 0.12f, vertical = 26.dp),
            )
        }
    }
}
