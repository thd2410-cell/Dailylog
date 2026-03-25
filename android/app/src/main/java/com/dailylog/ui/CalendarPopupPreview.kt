package com.dailylog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Calendar Add Popup Only (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Calendar Add Popup Only (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Calendar Add Popup Only (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CalendarAddPopupOnlyPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            AddCalendarEventDialogContent(
                initialDate = "2026-03-13",
                title = "팀 회의",
                onTitleChange = {},
                place = "서울 강남구",
                onPlaceChange = {},
                hasSpecificTime = true,
                onHasSpecificTimeChange = {},
                hasAlarm = true,
                onHasAlarmChange = {},
                startTime = "09:30",
                onStartTimeClick = {},
                error = "",
                onDismiss = {},
                onSaveClick = {},
                onDelete = null,
            )
        }
    }
}
