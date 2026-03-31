package com.dailylog.util

import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.screens.displayDateRaw
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

private val koreaZoneId: ZoneId = ZoneId.of("Asia/Seoul")

fun currentOperationalDateKst(now: LocalDateTime = LocalDateTime.now(koreaZoneId)): LocalDate {
    return if (now.hour < 5) now.toLocalDate().minusDays(1) else now.toLocalDate()
}

fun DiaryEntryRes.operationalDiaryDate(): String? {
    return displayDateRaw().takeIf { it.length == 10 }
}
