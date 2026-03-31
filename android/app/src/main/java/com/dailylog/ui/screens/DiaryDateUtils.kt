package com.dailylog.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dailylog.data.remote.dto.DiaryEntryRes
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DiaryBusinessDayStart: LocalTime = LocalTime.of(5, 0)
private val DiaryDisplayFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN)

internal data class DiaryTitleLayoutMetrics(
    val width: Dp,
    val firstLineWidth: Dp,
    val height: Dp,
    val extraHeight: Dp,
)

private fun adjustDiaryDisplayDate(rawDateTime: String?): LocalDate? {
    if (rawDateTime.isNullOrBlank()) return null

    val offsetDateTime = runCatching { OffsetDateTime.parse(rawDateTime) }.getOrNull()
    if (offsetDateTime != null) {
        val localDateTime = offsetDateTime.toLocalDateTime()
        return if (localDateTime.toLocalTime().isBefore(DiaryBusinessDayStart)) {
            localDateTime.toLocalDate().minusDays(1)
        } else {
            localDateTime.toLocalDate()
        }
    }

    val localDateTime = runCatching { LocalDateTime.parse(rawDateTime) }.getOrNull()
    if (localDateTime != null) {
        return if (localDateTime.toLocalTime().isBefore(DiaryBusinessDayStart)) {
            localDateTime.toLocalDate().minusDays(1)
        } else {
            localDateTime.toLocalDate()
        }
    }

    return runCatching { LocalDate.parse(rawDateTime.take(10)) }.getOrNull()
}

internal fun DiaryEntryRes.displayDateRaw(): String {
    return sessionDate?.takeIf { it.length == 10 }
        ?: adjustDiaryDisplayDate(createdAt)?.toString()
        ?: LocalDate.now().toString()
}

internal fun DiaryEntryRes.displayDateText(): String {
    val rawDate = displayDateRaw()
    return runCatching {
        LocalDate.parse(rawDate).format(DiaryDisplayFormatter)
    }.getOrDefault(rawDate)
}

@Composable
internal fun rememberDiaryTitleLayoutMetrics(
    title: String,
    maxWidth: Dp,
    style: TextStyle,
    baselineTitle: String = "오늘의 일기",
): DiaryTitleLayoutMetrics {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val maxWidthPx = with(density) { maxWidth.roundToPx() }

    val titleResult = remember(title, style, maxWidthPx) {
        textMeasurer.measure(
            text = AnnotatedString(title),
            style = style,
            constraints = Constraints(maxWidth = maxWidthPx),
        )
    }
    val baselineResult = remember(baselineTitle, style, maxWidthPx) {
        textMeasurer.measure(
            text = AnnotatedString(baselineTitle),
            style = style,
            constraints = Constraints(maxWidth = maxWidthPx),
        )
    }

    val titleHeight = with(density) { titleResult.size.height.toDp() }
    val titleWidth = with(density) { titleResult.size.width.toDp() }
    val titleFirstLineWidth = with(density) {
        titleResult.getLineRight(0).toDp()
    }
    val baselineHeight = with(density) { baselineResult.size.height.toDp() }
    return remember(titleHeight, baselineHeight) {
        DiaryTitleLayoutMetrics(
            width = titleWidth,
            firstLineWidth = titleFirstLineWidth,
            height = titleHeight,
            extraHeight = (titleHeight - baselineHeight).coerceAtLeast(0.dp),
        )
    }
}
