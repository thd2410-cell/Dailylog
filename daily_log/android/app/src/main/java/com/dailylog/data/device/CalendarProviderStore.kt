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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class CalendarProviderStore(private val context: Context) {

    fun hasPermissions(): Boolean {
        val readGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        val writeGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
        return readGranted && writeGranted
    }

    fun getEventsForDay(date: String): List<CalendarEventRes> {
        if (!hasPermissions()) return emptyList()

        val localDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return emptyList()
        val zone = ZoneId.systemDefault()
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

            while (cursor.moveToNext()) {
                val eventId = cursor.getLong(eventIdIndex)
                val title = cursor.getString(titleIndex).orEmpty()
                val description = cursor.getString(descriptionIndex).orEmpty()
                val begin = cursor.getLong(beginIndex)
                val end = cursor.getLong(endIndex)

                events += CalendarEventRes(
                    eventId = "device:$eventId",
                    dateLocal = date,
                    title = title.ifBlank { "기기 캘린더 일정" },
                    description = description,
                    startTime = begin.toLocalTimeString(),
                    endTime = end.toLocalTimeString(),
                    source = "device_calendar",
                )
            }
        }

        return events
    }

    fun insertEvent(req: CalendarEventReq): CalendarEventRes? {
        if (!hasPermissions()) return null
        val calendarId = resolveWritableCalendarId() ?: return null
        val startDateTime = parseDateTime(req.dateLocal, req.startTime)
        val endDateTime = parseDateTime(req.dateLocal, req.endTime) ?: startDateTime?.plusHours(1)
        val zone = ZoneId.systemDefault()

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, req.title)
            put(CalendarContract.Events.DESCRIPTION, req.description)
            put(CalendarContract.Events.EVENT_TIMEZONE, zone.id)
            put(CalendarContract.Events.DTSTART, startDateTime?.atZone(zone)?.toInstant()?.toEpochMilli())
            put(CalendarContract.Events.DTEND, endDateTime?.atZone(zone)?.toInstant()?.toEpochMilli())
        }

        val insertedUri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values) ?: return null
        val eventId = ContentUris.parseId(insertedUri)

        return CalendarEventRes(
            eventId = "device:$eventId",
            dateLocal = req.dateLocal,
            title = req.title,
            description = req.description.orEmpty(),
            startTime = req.startTime.orEmpty(),
            endTime = req.endTime.orEmpty(),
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
        )

        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            "${CalendarContract.Calendars.VISIBLE} = 1 AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?",
            arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
            "${CalendarContract.Calendars.IS_PRIMARY} DESC, ${CalendarContract.Calendars._ID} ASC",
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
            if (cursor.moveToFirst()) return cursor.getLong(idIndex)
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
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    }
}
