package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.requireData
import java.time.YearMonth

class ProfileGraphRepository(
    private val api: ApiService,
) {
    suspend fun loadMissingMonths(
        currentCache: Map<YearMonth, List<CalendarItem>>,
        months: Set<YearMonth>,
    ): Map<YearMonth, List<CalendarItem>> {
        var nextCache = currentCache
        months.forEach { month ->
            if (nextCache.containsKey(month)) return@forEach
            val items = runCatching { api.calendarMonth(month.toString()).requireData() }.getOrDefault(emptyList())
            nextCache = nextCache + (month to items)
        }
        return nextCache
    }
}
