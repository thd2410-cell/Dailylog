package com.dailylog.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dailylog.R

@Composable
fun StartupPermissionDialog(
    needsMicPermission: Boolean,
    needsCalendarPermission: Boolean,
    needsNotificationPermission: Boolean,
    canDismiss: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(enabled = true) {
        if (canDismiss) onDismiss()
    }
    val context = LocalContext.current
    var confirmTapCount by rememberSaveable { mutableIntStateOf(0) }

    val requiredItems = buildList {
        if (needsMicPermission) add("마이크")
        if (needsCalendarPermission) add("캘린더")
    }
    val optionalItems = buildList {
        if (needsNotificationPermission) add("알림")
    }

    val permissionMessage = buildString {
        if (requiredItems.isNotEmpty()) {
            append("필수 권한\n")
            append(requiredItems.joinToString(separator = "\n") { "• $it" })
        }
        if (optionalItems.isNotEmpty()) {
            if (isNotBlank()) append("\n\n")
            append("선택 권한\n")
            append(optionalItems.joinToString(separator = "\n") { "• $it" })
        }
    }

    if (requiredItems.isEmpty() && optionalItems.isEmpty()) return

    LaunchedEffect(needsMicPermission, needsCalendarPermission, needsNotificationPermission, canDismiss) {
        confirmTapCount = 0
    }

    val handleConfirm: () -> Unit = {
        if (confirmTapCount >= 1) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            )
        } else {
            confirmTapCount += 1
            onConfirm()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000))
                .clickable(enabled = false, onClick = {})
                .zIndex(0f),
        )

        Box(
            modifier = Modifier
                .width(320.dp)
                .height(360.dp)
                .zIndex(1f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "앱 사용을 위해\n권한 설정이 필요해요",
                        fontFamily = AppBodyFamily,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = permissionMessage,
                        fontFamily = AppBodyFamily,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp,
                    )
                }

                if (canDismiss) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(144.dp)
                                .height(42.dp)
                                .clickable(onClick = handleConfirm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.lightbrownbox),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds,
                            )
                            Text(
                                text = "권한 허용하기",
                                fontFamily = AppBodyFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(96.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFD96B6B))
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "닫기",
                                fontFamily = AppBodyFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .width(214.dp)
                            .height(42.dp)
                            .clickable(onClick = handleConfirm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lightbrownbox),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds,
                        )
                        Text(
                            text = "권한 허용하기",
                            fontFamily = AppBodyFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
