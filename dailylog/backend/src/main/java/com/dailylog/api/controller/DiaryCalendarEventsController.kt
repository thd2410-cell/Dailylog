package com.dailylog.api.controller

import com.dailylog.domain.model.CalendarEvent
import com.dailylog.domain.model.DiaryEntry
import com.dailylog.domain.model.DiaryPhoto
import com.dailylog.domain.model.Event
import com.dailylog.domain.repository.*
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.YearMonth
import java.util.UUID

// ── DiaryController ────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/diary")
class DiaryController(
    private val diaryRepo: DiaryEntryRepository,
    private val photoRepo: DiaryPhotoRepository,
    @Value("\${upload.dir:uploads}") private val uploadDir: String,
    @Value("\${upload.base-url:http://localhost:8080/uploads}") private val baseUrl: String,
) {

    @GetMapping("/entry/today")
    fun today(): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry  = diaryRepo.findTopByUserIdAndIsArchivedFalseOrderByCreatedAtDesc(userId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "오늘 일기 없음")
        return entryToMap(entry)
    }

    @GetMapping("/entries/{entryId}")
    fun getById(@PathVariable entryId: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry  = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return entryToMap(entry)
    }

    // di-f-003: 일기 텍스트 수정
    @PutMapping("/entries/{entryId}")
    fun updateEntry(@PathVariable entryId: String, @RequestBody req: DiaryUpdateReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        req.title?.let { entry.title = it }
        req.content?.let { entry.content = it }
        req.highlights?.let { entry.highlights = it }
        req.challenges?.let { entry.challenges = it }
        entry.updatedAt = OffsetDateTime.now()
        return entryToMap(diaryRepo.save(entry))
    }

    // di-f-003: 일기 보관
    @PostMapping("/entries/{entryId}/archive")
    fun archiveEntry(@PathVariable entryId: String): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        val entry = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        entry.isArchived = true
        entry.updatedAt = OffsetDateTime.now()
        diaryRepo.save(entry)
        return mapOf("ok" to true)
    }

    @DeleteMapping("/entries/{entryId}/archive")
    fun unarchiveEntry(@PathVariable entryId: String): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        val entry = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        entry.isArchived = false
        entry.updatedAt = OffsetDateTime.now()
        diaryRepo.save(entry)
        return mapOf("ok" to true)
    }

    // di-f-002: 사진 목록
    @GetMapping("/entries/{entryId}/photos")
    fun getPhotos(@PathVariable entryId: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val entry = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return photoRepo.findByEntryIdOrderBySortOrder(UUID.fromString(entryId)).map { photoToMap(it) }
    }

    // di-f-002: 사진 업로드
    @PostMapping("/entries/{entryId}/photos", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun uploadPhoto(
        @PathVariable entryId: String,
        @RequestParam("file") file: MultipartFile,
        @RequestParam("sortOrder", required = false, defaultValue = "0") sortOrder: Int,
        @RequestParam("rotation", required = false, defaultValue = "0") rotation: Int,
    ): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry = diaryRepo.findById(UUID.fromString(entryId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)

        val dir = File(uploadDir).also { it.mkdirs() }
        val ext = file.originalFilename?.substringAfterLast(".", "jpg") ?: "jpg"
        val filename = "${UUID.randomUUID()}.$ext"
        file.transferTo(File(dir, filename))
        val url = "$baseUrl/$filename"
        val photo = photoRepo.save(DiaryPhoto(
            entryId   = UUID.fromString(entryId),
            userId    = userId,
            url       = url,
            sortOrder = sortOrder,
            metadata  = mapOf("rotation" to rotation),
        ))
        return photoToMap(photo)
    }

    // di-f-002: 사진 삭제
    @DeleteMapping("/entries/{entryId}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePhoto(@PathVariable entryId: String, @PathVariable photoId: String) {
        val userId = SecurityUtils.currentUserId()
        val photo = photoRepo.findById(UUID.fromString(photoId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (photo.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        File("$uploadDir/${photo.url.substringAfterLast("/")}").delete()
        photoRepo.delete(photo)
    }

    fun entryToMap(e: DiaryEntry): Map<String, Any> {
        val photos = photoRepo.findByEntryIdOrderBySortOrder(e.entryId).map { photoToMap(it) }
        return mapOf(
            "entry_id"         to e.entryId.toString(),
            "title"            to e.title,
            "content"          to e.content,
            "tags"             to e.tags.toList(),
            "mood_vector"      to e.moodVector,
            "dominant_emotion" to (e.dominantEmotion ?: "neutral"),
            "ekman_emotions"   to e.ekmanEmotions,
            "wellness_metrics" to e.wellnessMetrics,
            "highlights"       to e.highlights,
            "challenges"       to e.challenges,
            "tomorrow_action"  to e.tomorrowAction,
            "is_archived"      to e.isArchived,
            "photos"           to photos,
            "created_at"       to e.createdAt.toString(),
            "updated_at"       to (e.updatedAt?.toString() ?: e.createdAt.toString()),
        )
    }

    private fun photoToMap(p: DiaryPhoto) = mapOf(
        "photo_id"   to p.photoId.toString(),
        "url"        to p.url,
        "sort_order" to p.sortOrder,
        "metadata"   to p.metadata,
        "created_at" to p.createdAt.toString(),
    )
}

data class DiaryUpdateReq(
    val title: String? = null,
    val content: String? = null,
    val highlights: List<String>? = null,
    val challenges: List<String>? = null,
)

// ── CalendarController ────────────────────────────────────────────────────────
@RestController
@RequestMapping("/calendar")
class CalendarController(
    private val diaryRepo: DiaryEntryRepository,
    private val calEventRepo: CalendarEventRepository,
) {

    @GetMapping
    fun month(@RequestParam month: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val ym     = YearMonth.parse(month)
        val from   = ym.atDay(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val to     = ym.atEndOfMonth().plusDays(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val diaries = diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            mapOf(
                "date"             to it.createdAt.toLocalDate().toString(),
                "entry_id"         to it.entryId.toString(),
                "title"            to it.title,
                "mood_vector"      to it.moodVector,
                "dominant_emotion" to (it.dominantEmotion ?: "neutral"),
                "wellness_metrics" to it.wellnessMetrics,
            )
        }
        return diaries
    }

    @GetMapping("/day")
    fun day(@RequestParam date: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val d      = LocalDate.parse(date)
        val from   = d.atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val to     = d.plusDays(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val diaries = diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            mapOf(
                "entry_id"         to it.entryId.toString(),
                "title"            to it.title,
                "content"          to it.content,
                "tags"             to it.tags.toList(),
                "mood_vector"      to it.moodVector,
                "dominant_emotion" to (it.dominantEmotion ?: "neutral"),
                "ekman_emotions"   to it.ekmanEmotions,
                "wellness_metrics" to it.wellnessMetrics,
                "highlights"       to it.highlights,
                "challenges"       to it.challenges,
                "tomorrow_action"  to it.tomorrowAction,
                "is_archived"      to it.isArchived,
                "photos"           to emptyList<Any>(),
                "created_at"       to it.createdAt.toString(),
                "updated_at"       to (it.updatedAt?.toString() ?: it.createdAt.toString()),
            )
        }
        val events = calEventRepo.findByUserIdAndDateLocalOrderByStartTimeAsc(userId, d).map { eventToMap(it) }
        return mapOf(
            "date"    to date,
            "diaries" to diaries,
            "events"  to events,
        )
    }

    // ── CalendarEvent CRUD ────────────────────────────────────────────────────

    @GetMapping("/events")
    fun listEvents(
        @RequestParam(required = false) date: String?,
        @RequestParam(required = false) from: String?,
        @RequestParam(required = false) to: String?,
    ): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        return when {
            date != null -> {
                val d = LocalDate.parse(date)
                calEventRepo.findByUserIdAndDateLocalOrderByStartTimeAsc(userId, d).map { eventToMap(it) }
            }
            from != null && to != null -> {
                calEventRepo.findByUserIdAndDateRange(userId, LocalDate.parse(from), LocalDate.parse(to))
                    .map { eventToMap(it) }
            }
            else -> {
                // 이번 달 기본
                val ym = YearMonth.now()
                calEventRepo.findByUserIdAndDateRange(userId, ym.atDay(1), ym.atEndOfMonth())
                    .map { eventToMap(it) }
            }
        }
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    fun createEvent(@Valid @RequestBody req: CalendarEventReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val event = calEventRepo.save(CalendarEvent(
            userId      = userId,
            dateLocal   = LocalDate.parse(req.dateLocal),
            title       = req.title,
            description = req.description,
            startTime   = req.startTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
            endTime     = req.endTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
            source      = "manual",
        ))
        return eventToMap(event)
    }

    @PutMapping("/events/{eventId}")
    fun updateEvent(@PathVariable eventId: String, @Valid @RequestBody req: CalendarEventReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val event = calEventRepo.findById(UUID.fromString(eventId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (event.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        event.dateLocal   = LocalDate.parse(req.dateLocal)
        event.title       = req.title
        event.description = req.description
        event.startTime   = req.startTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        event.endTime     = req.endTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        event.updatedAt   = OffsetDateTime.now()
        return eventToMap(calEventRepo.save(event))
    }

    @DeleteMapping("/events/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteEvent(@PathVariable eventId: String) {
        val userId = SecurityUtils.currentUserId()
        val event = calEventRepo.findById(UUID.fromString(eventId))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (event.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        calEventRepo.delete(event)
    }

    private fun eventToMap(e: CalendarEvent) = mapOf(
        "event_id"    to e.eventId.toString(),
        "date_local"  to e.dateLocal.toString(),
        "title"       to e.title,
        "description" to (e.description ?: ""),
        "start_time"  to (e.startTime?.toString() ?: ""),
        "end_time"    to (e.endTime?.toString() ?: ""),
        "source"      to e.source,
        "entry_id"    to (e.entryId?.toString() ?: ""),
        "created_at"  to e.createdAt.toString(),
        "updated_at"  to e.updatedAt.toString(),
    )
}

data class CalendarEventReq(
    @field:NotBlank val dateLocal: String,
    @field:NotBlank val title: String,
    val description: String? = null,
    val startTime: String? = null,   // "HH:mm"
    val endTime: String? = null,
)

// ── InsightController — 웰니스 그래프 ──────────────────────────────────────────
@RestController
@RequestMapping("/insight")
class InsightController(private val diaryRepo: DiaryEntryRepository) {

    @GetMapping("/graph")
    fun graph(@RequestParam(defaultValue = "week") range: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val days = when (range) { "month" -> 30L; else -> 7L }
        val from = OffsetDateTime.now().minusDays(days)
        val entries = diaryRepo.findByUserIdSince(userId, from)

        val points = entries.map { e ->
            val wm = e.wellnessMetrics.ifEmpty {
                // 하위 호환: 3축 → 6축 변환
                val mv = e.moodVector
                fun norm(v: Double) = ((v + 1.0) / 2.0).coerceIn(0.0, 1.0)
                mapOf(
                    "stability"   to norm(mv["stability"] ?: 0.0),
                    "achievement" to norm(mv["satisfaction"] ?: 0.0),
                    "energy"      to norm(mv["vitality"] ?: 0.0),
                    "connection"  to 0.5,
                    "joy"         to norm(mv["satisfaction"] ?: 0.0),
                    "ease"        to norm(mv["stability"] ?: 0.0),
                )
            }
            mapOf(
                "date"         to e.createdAt.toLocalDate().toString(),
                "stability"    to (wm["stability"] ?: 0.5),
                "achievement"  to (wm["achievement"] ?: 0.5),
                "energy"       to (wm["energy"] ?: 0.5),
                "connection"   to (wm["connection"] ?: 0.5),
                "joy"          to (wm["joy"] ?: 0.5),
                "ease"         to (wm["ease"] ?: 0.5),
                // 하위 호환
                "vitality"     to (wm["energy"] ?: 0.5),
                "satisfaction" to (wm["joy"] ?: 0.5),
            )
        }
        return mapOf("range" to range, "points" to points, "count" to points.size)
    }
}

// ── EventsController — 오프라인 큐 bulk 업로드 ───────────────────────────────
@RestController
@RequestMapping("/events")
class EventsController(private val eventRepo: EventRepository) {

    data class EventItem(
        val idempotencyKey: String,
        val timestamp: String,
        val eventType: String,
        val itemId: String? = null,
        val modelVersion: String? = null,
        val payload: Map<String, Any> = emptyMap(),
    )
    data class BulkReq(val events: List<EventItem>)

    @PostMapping("/bulk")
    fun bulk(@Valid @RequestBody req: BulkReq): Map<String, Int> {
        val userId   = SecurityUtils.currentUserId()
        val batch    = req.events.take(500)
        var inserted = 0

        batch.forEach { e ->
            val eid = try { UUID.fromString(e.idempotencyKey) }
                      catch (_: Exception) { UUID.nameUUIDFromBytes(e.idempotencyKey.toByteArray()) }

            if (!eventRepo.existsByEventId(eid)) {
                eventRepo.save(Event(
                    eventId      = eid,
                    userId       = userId,
                    timestamp    = OffsetDateTime.parse(e.timestamp),
                    eventType    = e.eventType,
                    itemId       = e.itemId,
                    modelVersion = e.modelVersion,
                    payload      = e.payload,
                ))
                inserted++
            }
        }
        return mapOf("inserted" to inserted, "skipped" to (batch.size - inserted))
    }
}
