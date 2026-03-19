package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.device.CalendarProviderStore
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.CalendarDayRes
import com.dailylog.data.remote.dto.CalendarEventReq
import com.dailylog.data.remote.dto.CalendarEventRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess
import java.time.YearMonth

data class CalendarMonthData(
    val entries: List<CalendarItem>,
    val holidayNames: Map<String, String>,
)

class CalendarRepository(
    private val api: ApiService,
    context: Context,
) {
    private val calendarProviderStore = CalendarProviderStore(context.applicationContext)

    suspend fun loadMonth(month: YearMonth): CalendarMonthData {
        val entries = runCatching {
            api.calendarMonth(month.toString()).requireData().days.map { it.toCalendarItem() }
        }.getOrDefault(emptyList())
        val holidayNames = buildBaseHolidayInfo(month) + calendarProviderStore.getHolidayInfoForMonth(month)
        return CalendarMonthData(entries = entries, holidayNames = holidayNames)
    }

    suspend fun loadDay(date: String): CalendarDayRes {
        val remoteDay = api.calendarDay(date).requireData()
        val deviceEvents = calendarProviderStore.getEventsForDay(date)
        return remoteDay.copy(events = mergeEvents(remoteDay.events, deviceEvents))
    }

    suspend fun createEvent(req: CalendarEventReq): Boolean {
        var success = false

        runCatching { api.createCalendarEvent(req).requireData() }
            .onSuccess { success = true }

        if (calendarProviderStore.insertEvent(req) != null) {
            success = true
        }

        return success
    }

    suspend fun updateEvent(eventId: String, req: CalendarEventReq): Result<CalendarEventRes> {
        return runCatching { api.updateCalendarEvent(eventId, req).requireData() }
    }

    suspend fun deleteEvent(eventId: String): Boolean {
        return if (eventId.startsWith("device:")) {
            calendarProviderStore.deleteEvent(eventId)
        } else {
            runCatching { api.deleteCalendarEvent(eventId).requireSuccess() }.isSuccess
        }
    }

    private fun mergeEvents(
        remoteEvents: List<CalendarEventRes>,
        deviceEvents: List<CalendarEventRes>,
    ): List<CalendarEventRes> {
        return (remoteEvents + deviceEvents)
            .distinctBy { it.eventId }
            .sortedWith(compareBy<CalendarEventRes> { it.startTime.ifBlank { "99:99" } }.thenBy { it.title })
    }

    private fun com.dailylog.data.remote.dto.CalendarMonthItemRes.toCalendarItem(): CalendarItem {
        return CalendarItem(
            date = date,
            entryId = entryId,
            title = title.orEmpty(),
            moodVector = moodVector,
            dominantEmotion = dominantEmotion ?: "neutral",
            wellnessMetrics = if (wellnessMetrics.isNotEmpty()) wellnessMetrics else wellnessScores,
        )
    }

    private fun buildBaseHolidayInfo(month: YearMonth): Map<String, String> {
        val fixedMonthDays = mapOf(
            "01-01" to "신정",
            "03-01" to "삼일절",
            "05-05" to "어린이날",
            "06-06" to "현충일",
            "08-15" to "광복절",
            "10-03" to "개천절",
            "10-09" to "한글날",
            "12-25" to "성탄절",
        )
        val movable = mapOf(
            2025 to mapOf(
                "2025-01-27" to "설날 연휴",
                "2025-01-28" to "설날 연휴",
                "2025-01-29" to "설날",
                "2025-01-30" to "설날 대체공휴일",
                "2025-05-06" to "어린이날 대체공휴일",
                "2025-06-03" to "대통령 선거일",
                "2025-10-05" to "추석 연휴",
                "2025-10-06" to "추석",
                "2025-10-07" to "추석 연휴",
                "2025-10-08" to "추석 대체공휴일",
            ),
            2026 to mapOf(
                "2026-02-16" to "설날 연휴",
                "2026-02-17" to "설날",
                "2026-02-18" to "설날 연휴",
                "2026-03-02" to "삼일절 대체공휴일",
                "2026-05-24" to "부처님오신날",
                "2026-05-25" to "부처님오신날 대체공휴일",
                "2026-06-03" to "전국동시지방선거",
                "2026-08-17" to "광복절 대체공휴일",
                "2026-09-24" to "추석 연휴",
                "2026-09-25" to "추석",
                "2026-09-26" to "추석 연휴",
                "2026-10-05" to "개천절 대체공휴일",
            ),
            2027 to mapOf(
                "2027-02-06" to "설날",
                "2027-02-08" to "설날 대체공휴일",
                "2027-05-13" to "부처님오신날",
                "2027-09-14" to "추석 연휴",
                "2027-09-15" to "추석",
                "2027-09-16" to "추석 연휴",
                "2027-10-11" to "한글날 대체공휴일",
            ),
        )

        val fixed = (1..month.lengthOfMonth())
            .map { month.atDay(it) }
            .mapNotNull { date ->
                val key = "%02d-%02d".format(date.monthValue, date.dayOfMonth)
                fixedMonthDays[key]?.let { holidayName -> date.toString() to holidayName }
            }
            .toMap()

        val movableForMonth = movable[month.year]
            .orEmpty()
            .filterKeys { it.startsWith("${month.year}-${"%02d".format(month.monthValue)}") }

        return fixed + movableForMonth
    }
}
