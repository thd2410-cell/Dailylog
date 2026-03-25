package com.dailylog.data.device

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarItem
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class CalendarProviderStore(private val context: Context) {

    private val seoulZone: ZoneId = ZoneId.of("Asia/Seoul")

    fun getHolidayDatesForMonth(month: YearMonth): Set<String> {
        return getHolidayInfoForMonth(month).keys
    }

    fun getHolidayInfoForMonth(month: YearMonth): Map<String, String> {
        if (!hasPermissions()) return emptyMap()

        val zone = seoulZone
        val startMillis = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
            ContentUris.appendId(this, startMillis)
            ContentUris.appendId(this, endMillis)
        }.build()

        val projection = arrayOf(
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
        )

        val holidayMap = linkedMapOf<String, String>()
        context.contentResolver.query(
            uri,
            projection,
            "${CalendarContract.Instances.VISIBLE} = 1",
            null,
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            val beginIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
            val calendarNameIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val begin = cursor.getLong(beginIndex)
                val title = cursor.getString(titleIndex).orEmpty()
                val allDay = cursor.getInt(allDayIndex) == 1
                val calendarName = cursor.getString(calendarNameIndex).orEmpty()

                if (!looksLikeKoreanHoliday(title = title, calendarName = calendarName, allDay = allDay)) continue

                val date = java.time.Instant.ofEpochMilli(begin)
                    .atZone(zone)
                    .toLocalDate()
                    .toString()
                holidayMap.putIfAbsent(date, normalizeHolidayLabel(date, title))
            }
        }

        return holidayMap
    }

    fun hasPermissions(): Boolean {
        val readGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        val writeGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
        return readGranted && writeGranted
    }

    fun getEventsForDay(date: String): List<CalendarEventRes> {
        if (!hasPermissions()) return emptyList()

        val localDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return emptyList()
        val zone = seoulZone
        val startMillis = localDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = localDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
            ContentUris.appendId(this, startMillis)
            ContentUris.appendId(this, endMillis)
        }.build()

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
        )

        val events = mutableListOf<CalendarEventRes>()
        context.contentResolver.query(
            uri,
            projection,
            "${CalendarContract.Instances.VISIBLE} = 1",
            null,
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            val eventIdIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val descriptionIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.DESCRIPTION)
            val beginIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val endIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
            val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
            val calendarNameIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val eventId = cursor.getLong(eventIdIndex)
                val title = cursor.getString(titleIndex).orEmpty()
                val description = cursor.getString(descriptionIndex).orEmpty()
                val begin = cursor.getLong(beginIndex)
                val end = cursor.getLong(endIndex)
                val allDay = cursor.getInt(allDayIndex) == 1
                val calendarName = cursor.getString(calendarNameIndex).orEmpty()
                val eventDate = resolveEventDate(begin = begin, allDay = allDay)

                if (shouldIgnoreCalendarEvent(title = title, calendarName = calendarName, allDay = allDay)) continue
                if (eventDate != localDate) continue

                events += CalendarEventRes(
                    eventId = "device:$eventId",
                    dateLocal = date,
                    title = title.ifBlank { "기기 캘린더 일정" },
                    description = description,
                    startTime = if (allDay) "" else begin.toLocalTimeString(),
                    endTime = if (allDay) "" else end.toLocalTimeString(),
                    source = "device_calendar",
                )
            }
        }

        return events
    }

    fun getEventItemsForMonth(month: YearMonth): List<CalendarItem> {
        if (!hasPermissions()) return emptyList()

        val zone = seoulZone
        val startMillis = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
            ContentUris.appendId(this, startMillis)
            ContentUris.appendId(this, endMillis)
        }.build()

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
            CalendarContract.Instances.ALL_DAY,
        )

        val itemsByDate = linkedMapOf<String, CalendarItem>()
        context.contentResolver.query(
            uri,
            projection,
            "${CalendarContract.Instances.VISIBLE} = 1",
            null,
            "${CalendarContract.Instances.BEGIN} ASC",
        )?.use { cursor ->
            val eventIdIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val beginIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val calendarNameIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)
            val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)

            while (cursor.moveToNext()) {
                val eventId = cursor.getLong(eventIdIndex)
                val title = cursor.getString(titleIndex).orEmpty()
                val begin = cursor.getLong(beginIndex)
                val calendarName = cursor.getString(calendarNameIndex).orEmpty()
                val allDay = cursor.getInt(allDayIndex) == 1

                if (shouldIgnoreCalendarEvent(title = title, calendarName = calendarName, allDay = allDay)) continue

                val date = resolveEventDate(begin = begin, allDay = allDay).toString()

                itemsByDate.putIfAbsent(
                    date,
                    CalendarItem(
                        date = date,
                        entryId = "device:$eventId",
                        title = title.ifBlank { "기기 캘린더 일정" },
                        dominantEmotion = "neutral",
                    )
                )
            }
        }

        return itemsByDate.values.toList()
    }

    fun insertEvent(req: CalendarEventReq): CalendarEventRes? {
        if (!hasPermissions()) return null
        val calendarId = resolveWritableCalendarId() ?: return null
        val isAllDay = req.startTime.isNullOrBlank()
        val startDateTime = parseDateTime(req.dateLocal, req.startTime)
        val endDateTime = when {
            isAllDay -> parseDateTime(LocalDate.parse(req.dateLocal).plusDays(1).toString(), "00:00")
            else -> parseDateTime(req.dateLocal, req.endTime) ?: startDateTime?.plusHours(1)
        }
        val zone = seoulZone

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, req.title)
            put(CalendarContract.Events.DESCRIPTION, req.description)
            put(CalendarContract.Events.ALL_DAY, if (isAllDay) 1 else 0)
            put(
                CalendarContract.Events.EVENT_TIMEZONE,
                if (isAllDay) ZoneOffset.UTC.id else zone.id
            )
            put(
                CalendarContract.Events.DTSTART,
                if (isAllDay) {
                    LocalDate.parse(req.dateLocal).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                } else {
                    startDateTime?.atZone(zone)?.toInstant()?.toEpochMilli()
                }
            )
            put(
                CalendarContract.Events.DTEND,
                if (isAllDay) {
                    LocalDate.parse(req.dateLocal).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                } else {
                    endDateTime?.atZone(zone)?.toInstant()?.toEpochMilli()
                }
            )
        }

        val insertedUri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values) ?: return null
        val eventId = ContentUris.parseId(insertedUri)

        return CalendarEventRes(
            eventId = "device:$eventId",
            dateLocal = req.dateLocal,
            title = req.title,
            description = req.description.orEmpty(),
            startTime = if (isAllDay) "" else req.startTime.orEmpty(),
            endTime = if (isAllDay) "" else req.endTime.orEmpty(),
            source = "device_calendar",
        )
    }

    fun updateEvent(eventId: String, req: CalendarEventReq): CalendarEventRes? {
        if (!hasPermissions()) return null
        val providerId = eventId.removePrefix("device:").toLongOrNull() ?: return null
        val isAllDay = req.startTime.isNullOrBlank()
        val startDateTime = parseDateTime(req.dateLocal, req.startTime)
        val endDateTime = when {
            isAllDay -> parseDateTime(LocalDate.parse(req.dateLocal).plusDays(1).toString(), "00:00")
            else -> parseDateTime(req.dateLocal, req.endTime) ?: startDateTime?.plusHours(1)
        }
        val zone = seoulZone

        val values = ContentValues().apply {
            put(CalendarContract.Events.TITLE, req.title)
            put(CalendarContract.Events.DESCRIPTION, req.description)
            put(CalendarContract.Events.ALL_DAY, if (isAllDay) 1 else 0)
            put(
                CalendarContract.Events.EVENT_TIMEZONE,
                if (isAllDay) ZoneOffset.UTC.id else zone.id
            )
            put(
                CalendarContract.Events.DTSTART,
                if (isAllDay) {
                    LocalDate.parse(req.dateLocal).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                } else {
                    startDateTime?.atZone(zone)?.toInstant()?.toEpochMilli()
                }
            )
            put(
                CalendarContract.Events.DTEND,
                if (isAllDay) {
                    LocalDate.parse(req.dateLocal).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                } else {
                    endDateTime?.atZone(zone)?.toInstant()?.toEpochMilli()
                }
            )
        }

        val updated = context.contentResolver.update(
            ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, providerId),
            values,
            null,
            null,
        )
        if (updated <= 0) return null

        return CalendarEventRes(
            eventId = "device:$providerId",
            dateLocal = req.dateLocal,
            title = req.title,
            description = req.description.orEmpty(),
            startTime = if (isAllDay) "" else req.startTime.orEmpty(),
            endTime = if (isAllDay) "" else req.endTime.orEmpty(),
            source = "device_calendar",
        )
    }

    fun deleteEvent(eventId: String): Boolean {
        if (!hasPermissions()) return false
        val providerId = eventId.removePrefix("device:").toLongOrNull() ?: return false
        val deleted = context.contentResolver.delete(
            ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, providerId),
            null,
            null,
        )
        return deleted > 0
    }

    private fun resolveWritableCalendarId(): Long? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.VISIBLE,
            CalendarContract.Calendars.IS_PRIMARY,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
            CalendarContract.Calendars.ACCOUNT_TYPE,
        )

        val candidateQueries = listOf(
            Triple(
                "${CalendarContract.Calendars.VISIBLE} = 1 AND ${CalendarContract.Calendars.ACCOUNT_TYPE} = ? AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf("com.google", CalendarContract.Calendars.CAL_ACCESS_OWNER.toString()),
                "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
            Triple(
                "${CalendarContract.Calendars.VISIBLE} = 1 AND ${CalendarContract.Calendars.ACCOUNT_TYPE} = ? AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf("com.google", CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
            Triple(
                "${CalendarContract.Calendars.VISIBLE} = 1 AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_OWNER.toString()),
                "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
            Triple(
                "${CalendarContract.Calendars.VISIBLE} = 1 AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
            Triple(
                "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                "${CalendarContract.Calendars.VISIBLE} DESC, ${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
            Triple(
                null,
                null,
                "${CalendarContract.Calendars.VISIBLE} DESC, ${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
            ),
        )

        candidateQueries.forEach { (selection, selectionArgs, sortOrder) ->
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder,
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
                if (cursor.moveToFirst()) return cursor.getLong(idIndex)
            }
        }
        return null
    }

    private fun parseDateTime(date: String, time: String?): LocalDateTime? {
        val localDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return null
        val localTime = when {
            time.isNullOrBlank() -> LocalTime.of(0, 0)
            else -> runCatching { LocalTime.parse(time, DateTimeFormatter.ofPattern("H:mm")) }.getOrNull()
                ?: runCatching { LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm")) }.getOrNull()
                ?: LocalTime.of(0, 0)
        }
        return LocalDateTime.of(localDate, localTime)
    }

    private fun Long.toLocalTimeString(): String {
        if (this <= 0L) return ""
        return java.time.Instant.ofEpochMilli(this)
            .atZone(seoulZone)
            .toLocalTime()
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    private fun resolveEventDate(begin: Long, allDay: Boolean): LocalDate {
        val zone = if (allDay) ZoneOffset.UTC else seoulZone
        return java.time.Instant.ofEpochMilli(begin)
            .atZone(zone)
            .toLocalDate()
    }

    private fun normalizeHolidayLabel(date: String, title: String): String {
        val normalizedTitle = title.ifBlank { "공휴일" }
        if (!normalizedTitle.contains("쉬는날") && !normalizedTitle.contains("쉬는 날")) {
            return normalizedTitle
        }

        val substituteHolidayNames = mapOf(
            "2025-01-30" to "설날 대체공휴일",
            "2025-05-06" to "어린이날 대체공휴일",
            "2025-10-08" to "추석 대체공휴일",
            "2026-03-02" to "삼일절 대체공휴일",
            "2026-05-25" to "부처님오신날 대체공휴일",
            "2026-08-17" to "광복절 대체공휴일",
            "2026-10-05" to "개천절 대체공휴일",
            "2027-02-08" to "설날 대체공휴일",
            "2027-10-11" to "한글날 대체공휴일",
        )

        return substituteHolidayNames[date] ?: "대체공휴일"
    }

    private fun shouldIgnoreCalendarEvent(title: String, calendarName: String, allDay: Boolean): Boolean {
        return looksLikeKoreanHoliday(title, calendarName, allDay) ||
            looksLikeForeignHoliday(title, calendarName, allDay)
    }

    private fun looksLikeKoreanHoliday(title: String, calendarName: String, allDay: Boolean): Boolean {
        if (!allDay) return false
        val normalizedTitle = title.lowercase()
        val normalizedCalendar = calendarName.lowercase()

        return normalizedCalendar.contains("대한민국의 휴일") ||
            normalizedCalendar.contains("south korea") ||
            normalizedCalendar.contains("holidays in south korea") ||
            normalizedTitle.contains("설날") ||
            normalizedTitle.contains("추석") ||
            normalizedTitle.contains("삼일절") ||
            normalizedTitle.contains("광복절") ||
            normalizedTitle.contains("개천절") ||
            normalizedTitle.contains("한글날") ||
            normalizedTitle.contains("어린이날") ||
            normalizedTitle.contains("부처님오신날") ||
            normalizedTitle.contains("현충일") ||
            normalizedTitle.contains("기독탄신일") ||
            normalizedTitle.contains("신정") ||
            normalizedTitle.contains("대체공휴일")
    }

    private fun looksLikeForeignHoliday(title: String, calendarName: String, allDay: Boolean): Boolean {
        if (!allDay) return false
        val normalizedTitle = title.lowercase()
        val normalizedCalendar = calendarName.lowercase()
        val looksLikeHolidayCalendar =
            normalizedCalendar.contains("holiday") ||
                normalizedCalendar.contains("holidays") ||
                normalizedCalendar.contains("휴일") ||
                normalizedCalendar.contains("공휴일")
        val isKoreanCalendar =
            normalizedCalendar.contains("대한민국") ||
                normalizedCalendar.contains("south korea") ||
                normalizedCalendar.contains("korea")

        return looksLikeHolidayCalendar &&
            !isKoreanCalendar &&
            !normalizedTitle.contains("설날") &&
            !normalizedTitle.contains("추석")
    }
}
