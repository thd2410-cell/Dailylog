package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.DiaryEditReq
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.DiaryPhotoRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.CalendarMonthItemRes
import com.dailylog.data.remote.dto.toCalendarDayRes
import com.dailylog.data.remote.dto.toCalendarMonthRes
import com.dailylog.data.remote.dto.toDiaryEntry
import com.dailylog.data.remote.dto.toDiaryPhotoRes
import com.dailylog.data.remote.dto.objectList
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess
import com.dailylog.util.currentOperationalDateKst
import okhttp3.MultipartBody
import java.time.LocalDate
import java.time.YearMonth

data class DiaryAdjacentEntryIds(
    val prevEntryId: String? = null,
    val nextEntryId: String? = null,
)

class DiaryRepository(
    private val api: ApiService,
) {
    suspend fun getTodayEntry(): DiaryEntryRes {
        return getEntryForDate(currentOperationalDateKst().toString())
            ?: throw NoSuchElementException("오늘 일기가 없습니다.")
    }

    suspend fun getEntryForDate(date: String): DiaryEntryRes? {
        val day = api.calendarDay(date).requireData().toCalendarDayRes()
        val dayEntry = day.diaries.firstOrNull() ?: return null
        val entryId = dayEntry.entryId
        return if (!entryId.isNullOrBlank()) {
            runCatching { getEntryById(entryId) }.getOrElse { dayEntry.normalized() }
        } else {
            dayEntry.normalized()
        }
    }

    suspend fun getEntryById(entryId: String): DiaryEntryRes = api.diaryById(entryId).requireData().toDiaryEntry().normalized()

    suspend fun editDiary(entryId: String, req: DiaryEditReq): DiaryEntryRes {
        return api.editDiary(entryId, req).requireData().toDiaryEntry().normalized()
    }

    suspend fun archiveDiary(entryId: String): Boolean {
        return false
    }

    suspend fun getPhotos(entryId: String): List<DiaryPhotoRes> =
        api.getPhotos(entryId).requireData().let { node ->
            val items = node.objectList("photos", "items", "data").ifEmpty { node.objectList() }
            items.map { it.toDiaryPhotoRes().normalized() }
        }

    suspend fun uploadPhoto(
        entryId: String,
        file: MultipartBody.Part,
        sortOrder: Int = 0,
        rotation: Int = 0,
    ): DiaryPhotoRes {
        return api.uploadPhoto(entryId, file).requireData().toDiaryPhotoRes().normalized()
    }

    suspend fun deletePhoto(entryId: String, photoId: String) {
        api.deletePhoto(entryId, photoId).requireSuccess()
    }

    suspend fun findLatestEntry(): DiaryEntryRes? {
        val currentMonth = YearMonth.now()
        var recentEntryId: String? = null

        for (offset in 0..12) {
            val month = currentMonth.minusMonths(offset.toLong())
            val monthItems = runCatching {
                api.calendarMonth(month.toString()).requireData().toCalendarMonthRes().days.map { it.toCalendarItem() }
            }.getOrNull().orEmpty()
            val latestInMonth = monthItems
                .filter { it.entryId.isNotBlank() }
                .maxByOrNull { it.date }
            if (latestInMonth != null) {
                recentEntryId = latestInMonth.entryId
                break
            }
        }

        return recentEntryId?.let { entryId ->
            runCatching { getEntryById(entryId) }.getOrNull()
        }
    }

    suspend fun findAdjacentEntryIds(
        baseDate: String,
        currentEntryId: String,
        monthRadius: Int = 12,
    ): DiaryAdjacentEntryIds {
        val parsedBaseDate = runCatching { LocalDate.parse(baseDate) }.getOrNull()
            ?: return DiaryAdjacentEntryIds()
        val baseMonth = YearMonth.from(parsedBaseDate)
        val candidates = linkedMapOf<String, CalendarItem>()

        for (offset in -monthRadius..monthRadius) {
            val month = baseMonth.plusMonths(offset.toLong())
            val monthItems = runCatching {
                api.calendarMonth(month.toString()).requireData().toCalendarMonthRes().days.map { it.toCalendarItem() }
            }.getOrNull().orEmpty()

            monthItems
                .filter { it.entryId.isNotBlank() && it.entryId != currentEntryId }
                .forEach { item ->
                    candidates.putIfAbsent(item.entryId, item)
                }
        }

        val sortedEntries = candidates.values.sortedBy { it.date }
        return DiaryAdjacentEntryIds(
            prevEntryId = sortedEntries.lastOrNull { it.date < parsedBaseDate.toString() }?.entryId,
            nextEntryId = sortedEntries.firstOrNull { it.date > parsedBaseDate.toString() }?.entryId,
        )
    }

    private fun CalendarMonthItemRes.toCalendarItem(): CalendarItem {
        return CalendarItem(
            date = date,
            entryId = entryId,
            title = title.orEmpty(),
            moodVector = moodVector,
            dominantEmotion = dominantEmotion ?: "neutral",
            wellnessMetrics = if (wellnessMetrics.isNotEmpty()) wellnessMetrics else wellnessScores,
        )
    }

    private fun DiaryEntryRes.normalized(): DiaryEntryRes {
        return copy(
            content = content.ifBlank { body },
            photos = photos.map { it.normalized() },
        )
    }

    private fun DiaryPhotoRes.normalized(): DiaryPhotoRes {
        val normalizedOrder = displayOrder.takeIf { it > 0 } ?: sortOrder
        return copy(
            url = url.ifBlank { imageUrl },
            displayOrder = normalizedOrder,
            sortOrder = normalizedOrder,
            positionX = positionX.coerceIn(0, 1000),
            positionY = positionY.coerceIn(0, 1000),
        )
    }
}
