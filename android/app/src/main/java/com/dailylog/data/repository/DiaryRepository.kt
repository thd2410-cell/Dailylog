package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.DiaryEditReq
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.DiaryPhotoRes
import com.dailylog.data.remote.dto.CalendarItem
import com.dailylog.data.remote.dto.CalendarMonthItemRes
import com.dailylog.data.remote.dto.toCalendarMonthRes
import com.dailylog.data.remote.dto.toDiaryEntry
import com.dailylog.data.remote.dto.toDiaryPhotoRes
import com.dailylog.data.remote.dto.objectList
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess
import okhttp3.MultipartBody
import java.time.YearMonth

class DiaryRepository(
    private val api: ApiService,
) {
    suspend fun getTodayEntry(): DiaryEntryRes = api.diaryToday().requireData().toDiaryEntry().normalized()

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
        return api.uploadPhoto(entryId, file, sortOrder, rotation).requireData().toDiaryPhotoRes().normalized()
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
        } ?: runCatching { getTodayEntry() }.getOrNull()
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
