package com.dailylog.diary.api

import com.dailylog.diary.application.DiaryService
import com.dailylog.diary.application.DiaryUpdateCommand
import com.dailylog.diary.application.UploadDiaryPhotoCommand
import com.dailylog.infrastructure.security.SecurityUtils
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

data class DiaryUpdateReq(
    val title: String? = null,
    val body: String? = null,
    val content: String? = null,
)

@RestController
@RequestMapping("/diary")
class DiaryController(
    private val diaryService: DiaryService,
) {

    @GetMapping("/entry/today")
    fun today(): Map<String, Any> = diaryService.getToday(SecurityUtils.currentUserId())

    @GetMapping("/entries/{entryId}")
    fun getById(@PathVariable entryId: String): Map<String, Any> =
        diaryService.getById(SecurityUtils.currentUserId(), entryId)

    @PutMapping("/entries/{entryId}")
    fun updateEntry(@PathVariable entryId: String, @RequestBody req: DiaryUpdateReq): Map<String, Any> =
        diaryService.updateEntry(
            DiaryUpdateCommand(SecurityUtils.currentUserId(), entryId, req.title, req.body, req.content),
        )

    @GetMapping("/entries/{entryId}/photos")
    fun getPhotos(@PathVariable entryId: String): List<Map<String, Any>> =
        diaryService.getPhotos(SecurityUtils.currentUserId(), entryId)

    @PostMapping("/entries/{entryId}/photos", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun uploadPhoto(
        @PathVariable entryId: String,
        @RequestParam("file") file: MultipartFile,
        @RequestParam("sortOrder", required = false, defaultValue = "0") sortOrder: Int,
    ): Map<String, Any> = diaryService.uploadPhoto(
        UploadDiaryPhotoCommand(SecurityUtils.currentUserId(), entryId, file, sortOrder),
    )

    @DeleteMapping("/entries/{entryId}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePhoto(@PathVariable entryId: String, @PathVariable photoId: String) {
        diaryService.deletePhoto(SecurityUtils.currentUserId(), entryId, photoId)
    }
}

