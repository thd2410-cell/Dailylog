package com.dailylog.diary.application

import com.dailylog.diary.domain.model.Diary
import com.dailylog.diary.domain.model.DiaryPhoto
import com.dailylog.diary.domain.repository.DiaryPhotoRepository
import com.dailylog.diary.domain.repository.DiaryRepository
import com.dailylog.recommendation.domain.repository.DailyInsightRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException
import java.io.File
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

data class DiaryUpdateCommand(val userId: UUID, val entryId: String, val title: String?, val body: String?, val content: String?)
data class UploadDiaryPhotoCommand(val userId: UUID, val entryId: String, val file: MultipartFile, val sortOrder: Int)

@Service
class DiaryService(
    private val diaryRepo: DiaryRepository,
    private val photoRepo: DiaryPhotoRepository,
    private val insightRepo: DailyInsightRepository,
    @Value("\${upload.dir:uploads}") private val uploadDir: String,
    @Value("\${upload.base-url:http://localhost:8080/uploads}") private val baseUrl: String,
) {
    fun getToday(userId: UUID): Map<String, Any> {
        val from = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC)
        val to = LocalDate.now().plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        val entry = diaryRepo.findByUserIdAndMonth(userId, from, to).firstOrNull()
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "today diary not found")
        return entryToMap(entry)
    }

    fun getById(userId: UUID, entryId: String): Map<String, Any> {
        val entry = diaryRepo.findById(entryId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid id"))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(entry, userId)
        return entryToMap(entry)
    }

    fun updateEntry(command: DiaryUpdateCommand): Map<String, Any> {
        val entry = diaryRepo.findById(command.entryId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(entry, command.userId)
        command.title?.let { entry.title = it }
        (command.body ?: command.content)?.let { entry.body = it }
        entry.updatedAt = OffsetDateTime.now()
        return entryToMap(diaryRepo.save(entry))
    }

    fun getPhotos(userId: UUID, entryId: String): List<Map<String, Any>> {
        val diaryId = entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry = diaryRepo.findById(diaryId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(entry, userId)
        return photoRepo.findByDiaryIdOrderByDisplayOrder(diaryId).map { photoToMap(it) }
    }

    fun uploadPhoto(command: UploadDiaryPhotoCommand): Map<String, Any> {
        val diaryId = command.entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry = diaryRepo.findById(diaryId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(entry, command.userId)

        val directory = File(uploadDir).also { it.mkdirs() }
        val ext = command.file.originalFilename?.substringAfterLast(".", "jpg") ?: "jpg"
        val filename = "${UUID.randomUUID()}.$ext"
        command.file.transferTo(File(directory, filename))

        val photo = photoRepo.save(
            DiaryPhoto(
                diaryId = diaryId,
                imageUrl = "$baseUrl/$filename",
                displayOrder = command.sortOrder,
                fileSize = command.file.size,
            ),
        )
        return photoToMap(photo)
    }

    fun deletePhoto(userId: UUID, entryId: String, photoId: String) {
        val photoIdLong = photoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val photo = photoRepo.findById(photoIdLong).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val diaryId = entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry = diaryRepo.findById(diaryId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(entry, userId)
        File("$uploadDir/${photo.imageUrl.substringAfterLast("/")}").delete()
        photoRepo.delete(photo)
    }

    private fun ensureOwner(entry: Diary, userId: UUID) {
        if (entry.userId != userId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
    }

    private fun entryToMap(entry: Diary): Map<String, Any> {
        val photos = photoRepo.findByDiaryIdOrderByDisplayOrder(entry.diaryId).map { photoToMap(it) }
        val insight = insightRepo.findByUserIdAndSessionId(entry.userId, entry.sessionId)
        return mapOf(
            "entry_id" to entry.diaryId.toString(),
            "title" to entry.title,
            "content" to (entry.body ?: ""),
            "ekman_emotions" to (insight?.ekmanEmotions ?: emptyMap<String, Double>()),
            "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
            "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
            "selected_axis" to (insight?.selectedAxis ?: ""),
            "photos" to photos,
            "created_at" to entry.createdAt.toString(),
            "updated_at" to (entry.updatedAt?.toString() ?: entry.createdAt.toString()),
            "tags" to entry.tags,
            "highlights" to entry.highlights,
            "challenges" to entry.challenges,
            "tomorrow_action" to emptyMap<String, Any>(),
            "mood_vector" to emptyMap<String, Double>(),
            "is_archived" to false,
        )
    }

    private fun photoToMap(photo: DiaryPhoto) = mapOf(
        "photo_id" to photo.photoId.toString(),
        "url" to photo.imageUrl,
        "sort_order" to photo.displayOrder,
        "display_order" to photo.displayOrder,
        "uploaded_at" to photo.uploadedAt.toString(),
        "created_at" to photo.uploadedAt.toString(),
        "file_size" to (photo.fileSize ?: 0L),
    )
}

