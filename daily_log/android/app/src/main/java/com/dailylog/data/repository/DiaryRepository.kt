package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.DiaryEditReq
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.DiaryPhotoRes
import okhttp3.MultipartBody
import java.time.YearMonth

class DiaryRepository(
    private val api: ApiService,
) {
    suspend fun getTodayEntry(): DiaryEntryRes = api.diaryToday()

    suspend fun getEntryById(entryId: String): DiaryEntryRes = api.diaryById(entryId)

    suspend fun editDiary(entryId: String, req: DiaryEditReq): DiaryEntryRes {
        return api.editDiary(entryId, req)
    }

    suspend fun archiveDiary(entryId: String) {
        api.archiveDiary(entryId)
    }

    suspend fun getPhotos(entryId: String): List<DiaryPhotoRes> = api.getPhotos(entryId)

    suspend fun uploadPhoto(
        entryId: String,
        file: MultipartBody.Part,
        sortOrder: Int = 0,
        rotation: Int = 0,
    ): DiaryPhotoRes {
        return api.uploadPhoto(entryId, file, sortOrder, rotation)
    }

    suspend fun deletePhoto(entryId: String, photoId: String) {
        api.deletePhoto(entryId, photoId)
    }

    suspend fun findLatestEntry(): DiaryEntryRes? {
        val currentMonth = YearMonth.now()
        var recentEntryId: String? = null

        for (offset in 0..12) {
            val month = currentMonth.minusMonths(offset.toLong())
            val monthItems = runCatching { api.calendarMonth(month.toString()) }.getOrNull().orEmpty()
            val latestInMonth = monthItems.maxByOrNull { it.date }
            if (latestInMonth != null) {
                recentEntryId = latestInMonth.entryId
                break
            }
        }

        return recentEntryId?.let { entryId ->
            runCatching { getEntryById(entryId) }.getOrNull()
        } ?: runCatching { getTodayEntry() }.getOrNull()
    }
}
