package com.dailylog.data.repository

import android.util.Log
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.CalendarMonthItemRes
import com.dailylog.data.remote.dto.toCalendarDayRes
import com.dailylog.data.remote.dto.toCalendarMonthRes
import com.dailylog.data.remote.dto.requireData
import java.time.YearMonth

class ProfileGraphRepository(
    private val api: ApiService,
) {
    companion object {
        private const val TAG = "ProfileGraphRepository"
    }

    suspend fun loadMissingMonths(
        currentCache: Map<YearMonth, List<CalendarItem>>,
        months: Set<YearMonth>,
    ): Map<YearMonth, List<CalendarItem>> {
        var nextCache = currentCache
        months.forEach { month ->
            val items = runCatching {
                api.calendarMonth(month.toString()).requireData().toCalendarMonthRes().days.map { it.toCalendarItem() }
            }.onFailure { error ->
                Log.e(TAG, "calendarMonth failed month=$month", error)
            }.getOrDefault(emptyList())
            val mergedItems = items
                .groupBy { it.date }
                .values
                .map { sameDateItems ->
                    sameDateItems.maxWithOrNull(
                        compareBy<CalendarItem> { if (it.hasDiary) 1 else 0 }
                            .thenBy { if (it.moodVector.isNotEmpty()) 1 else 0 }
                            .thenBy { if (it.wellnessMetrics.isNotEmpty()) 1 else 0 }
                    ) ?: sameDateItems.first()
                }
            Log.d(
                TAG,
                "calendarMonth month=$month rawDays=${items.size} mergedDays=${mergedItems.size} dates=${
                    mergedItems.joinToString(prefix = "[", postfix = "]") {
                        "${it.date}:${if (it.hasDiary) "diary" else "empty"}"
                    }
                }",
            )
            val enrichedItems = mergedItems.map { item ->
                if (!item.hasDiary) return@map item
                runCatching {
                    Log.d(TAG, "calendarDay request date=${item.date}")
                    val dayRes = api.calendarDay(item.date).requireData().toCalendarDayRes()
                    val diary = dayRes.diaries.firstOrNull()
                    Log.d(
                        TAG,
                        "calendarDay success date=${item.date} diaries=${dayRes.diaries.size} " +
                            "mood=${diary?.moodVector?.toString().orEmpty()} " +
                            "dominant=${diary?.dominantEmotion.orEmpty()}",
                    )
                    if (diary != null) {
                        item.copy(
                            moodVector = diary.moodVector.ifEmpty { diary.ekmanEmotions },
                            dominantEmotion = diary.dominantEmotion,
                            wellnessMetrics = diary.wellnessMetrics,
                        )
                    } else {
                        item
                    }
                }.onFailure { error ->
                    Log.e(TAG, "calendarDay failed date=${item.date}", error)
                }.getOrDefault(item)
            }
            nextCache = nextCache + (month to enrichedItems)
        }
        return nextCache
    }

    private fun CalendarMonthItemRes.toCalendarItem(): CalendarItem {
        return CalendarItem(
            date = date,
            entryId = entryId,
            title = title.orEmpty(),
            hasDiary = hasDiary,
            moodVector = emptyMap(),
            dominantEmotion = "neutral",
            wellnessMetrics = emptyMap(),
        )
    }
}
