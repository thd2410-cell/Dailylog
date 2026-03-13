package com.dailylog.api.controller

import com.dailylog.domain.model.Diary
import com.dailylog.domain.model.DiaryPhoto
import com.dailylog.domain.model.TodoItem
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
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneOffset
import java.util.UUID

// ── DiaryController ────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/diary")
class DiaryController(
    private val diaryRepo: DiaryRepository,
    private val photoRepo: DiaryPhotoRepository,
    private val insightRepo: DailyInsightRepository,
    @Value("\${upload.dir:uploads}") private val uploadDir: String,
    @Value("\${upload.base-url:http://localhost:8080/uploads}") private val baseUrl: String,
) {

    @GetMapping("/entry/today")
    fun today(): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val from   = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC)
        val to     = LocalDate.now().plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        val entry  = diaryRepo.findByUserIdAndMonth(userId, from, to).firstOrNull()
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "오늘 일기 없음")
        return entryToMap(entry)
    }

    @GetMapping("/entries/{entryId}")
    fun getById(@PathVariable entryId: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry  = diaryRepo.findById(entryId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid id"))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return entryToMap(entry)
    }

    @PutMapping("/entries/{entryId}")
    fun updateEntry(@PathVariable entryId: String, @RequestBody req: DiaryUpdateReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry  = diaryRepo.findById(entryId.toLongOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST))
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        req.title?.let { entry.title = it }
        req.body?.let  { entry.body  = it }
        entry.updatedAt = OffsetDateTime.now()
        return entryToMap(diaryRepo.save(entry))
    }

    // di-f-002: 사진 목록
    @GetMapping("/entries/{entryId}/photos")
    fun getPhotos(@PathVariable entryId: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val did    = entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry  = diaryRepo.findById(did).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        return photoRepo.findByDiaryIdOrderByDisplayOrder(did).map { photoToMap(it) }
    }

    // di-f-002: 사진 업로드
    @PostMapping("/entries/{entryId}/photos", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun uploadPhoto(
        @PathVariable entryId: String,
        @RequestParam("file") file: MultipartFile,
        @RequestParam("sortOrder", required = false, defaultValue = "0") sortOrder: Int,
    ): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val did    = entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry  = diaryRepo.findById(did).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)

        val dir      = File(uploadDir).also { it.mkdirs() }
        val ext      = file.originalFilename?.substringAfterLast(".", "jpg") ?: "jpg"
        val filename = "${UUID.randomUUID()}.$ext"
        file.transferTo(File(dir, filename))

        val photo = photoRepo.save(DiaryPhoto(
            diaryId      = did,
            imageUrl     = "$baseUrl/$filename",
            displayOrder = sortOrder,
            fileSize     = file.size,
        ))
        return photoToMap(photo)
    }

    // di-f-002: 사진 삭제
    @DeleteMapping("/entries/{entryId}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePhoto(@PathVariable entryId: String, @PathVariable photoId: String) {
        val userId  = SecurityUtils.currentUserId()
        val pid     = photoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val photo   = photoRepo.findById(pid).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val did     = entryId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val entry   = diaryRepo.findById(did).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (entry.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        File("$uploadDir/${photo.imageUrl.substringAfterLast("/")}").delete()
        photoRepo.delete(photo)
    }

    fun entryToMap(e: Diary): Map<String, Any> {
        val photos  = photoRepo.findByDiaryIdOrderByDisplayOrder(e.diaryId).map { photoToMap(it) }
        val insight = insightRepo.findByUserIdAndSessionId(e.userId, e.sessionId)
        return mapOf(
            "entry_id"         to e.diaryId.toString(),
            "title"            to e.title,
            "content"          to (e.body ?: ""),
            "ekman_emotions"   to (insight?.ekmanEmotions ?: emptyMap<String, Double>()),
            "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
            "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
            "selected_axis"    to (insight?.selectedAxis ?: ""),
            "photos"           to photos,
            "created_at"       to e.createdAt.toString(),
            "updated_at"       to (e.updatedAt?.toString() ?: e.createdAt.toString()),
            "tags"             to e.tags,
            "highlights"       to e.highlights,
            "challenges"       to e.challenges,
            "tomorrow_action"  to emptyMap<String, Any>(),
            "mood_vector"      to emptyMap<String, Double>(),
            "is_archived"      to false,
        )
    }

    private fun photoToMap(p: DiaryPhoto) = mapOf(
        "photo_id"      to p.photoId.toString(),
        "url"           to p.imageUrl,
        "sort_order"    to p.displayOrder,
        "display_order" to p.displayOrder,
        "uploaded_at"   to p.uploadedAt.toString(),
        "created_at"    to p.uploadedAt.toString(),
        "file_size"     to (p.fileSize ?: 0L),
    )
}

data class DiaryUpdateReq(
    val title: String? = null,
    val body: String? = null,
    // 하위 호환
    val content: String? = null,
)

// ── CalendarController (일기 + 할 일) ─────────────────────────────────────────
@RestController
@RequestMapping("/calendar")
class CalendarController(
    private val diaryRepo: DiaryRepository,
    private val photoRepo: DiaryPhotoRepository,
    private val sessionRepo: ConversationSessionRepository,
    private val todoRepo: TodoItemRepository,
    private val insightRepo: DailyInsightRepository,
) {

    @GetMapping
    fun month(@RequestParam month: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val ym     = YearMonth.parse(month)
        val from   = ym.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        val to     = ym.atEndOfMonth().plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        return diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            val insight = insightRepo.findByUserIdAndSessionId(userId, it.sessionId)
            mapOf(
                "date"             to it.createdAt.toLocalDate().toString(),
                "entry_id"         to it.diaryId.toString(),
                "title"            to it.title,
                "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { e -> e.value }?.key ?: "neutral"),
                "mood_vector"      to emptyMap<String, Double>(),
            )
        }
    }

    @GetMapping("/day")
    fun day(@RequestParam date: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val d      = LocalDate.parse(date)
        val from   = d.atStartOfDay().atOffset(ZoneOffset.UTC)
        val to     = d.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)

        val diaries = diaryRepo.findByUserIdAndMonth(userId, from, to).map { diary ->
            val insight = insightRepo.findByUserIdAndSessionId(userId, diary.sessionId)
            mapOf(
                "entry_id"         to diary.diaryId.toString(),
                "title"            to diary.title,
                "content"          to (diary.body ?: ""),
                "ekman_emotions"   to (insight?.ekmanEmotions ?: emptyMap<String, Double>()),
                "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
                "selected_axis"    to (insight?.selectedAxis ?: ""),
                "photos"           to photoRepo.findByDiaryIdOrderByDisplayOrder(diary.diaryId).map { p ->
                    mapOf("photo_id" to p.photoId.toString(), "url" to p.imageUrl, "sort_order" to p.displayOrder)
                },
                "created_at"       to diary.createdAt.toString(),
                "updated_at"       to (diary.updatedAt?.toString() ?: diary.createdAt.toString()),
                "tags"             to diary.tags,
                "highlights"       to diary.highlights,
                "challenges"       to diary.challenges,
                "tomorrow_action"  to emptyMap<String, Any>(),
                "mood_vector"      to emptyMap<String, Double>(),
                "is_archived"      to false,
            )
        }

        val todos = todoRepo.findByUserIdAndDateRange(
            userId, d.atStartOfDay().atOffset(ZoneOffset.UTC),
            d.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC),
        ).map { todoToMap(it) }

        return mapOf("date" to date, "diaries" to diaries, "events" to todos)
    }

    // ── TodoItem CRUD ─────────────────────────────────────────────────────────

    @GetMapping("/events")
    fun listTodos(
        @RequestParam(required = false) date: String?,
        @RequestParam(required = false) from: String?,
        @RequestParam(required = false) to: String?,
    ): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        return when {
            date != null -> {
                val d = LocalDate.parse(date)
                todoRepo.findByUserIdAndDateRange(
                    userId,
                    d.atStartOfDay().atOffset(ZoneOffset.UTC),
                    d.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC),
                ).map { todoToMap(it) }
            }
            from != null && to != null -> {
                todoRepo.findByUserIdAndDateRange(
                    userId,
                    LocalDate.parse(from).atStartOfDay().atOffset(ZoneOffset.UTC),
                    LocalDate.parse(to).plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC),
                ).map { todoToMap(it) }
            }
            else -> todoRepo.findByUserIdOrderByDueDateAsc(userId).map { todoToMap(it) }
        }
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    fun createTodo(@Valid @RequestBody req: TodoItemReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        // 오늘 세션 찾기 (없으면 임시 생성)
        val d = req.dateLocal?.let { LocalDate.parse(it) } ?: LocalDate.now()
        val session = sessionRepo.findByUserIdAndSessionDate(userId, d)
            ?: sessionRepo.save(com.dailylog.domain.model.ConversationSession(userId = userId, sessionDate = d))
        val todo = todoRepo.save(TodoItem(
            userId    = userId,
            sessionId = session.sessionId,
            content   = req.title,
            dueDate   = req.dateLocal?.let {
                runCatching { LocalDate.parse(it).atStartOfDay().atOffset(ZoneOffset.UTC) }.getOrNull()
            },
        ))
        return todoToMap(todo)
    }

    @PutMapping("/events/{todoId}")
    fun updateTodo(@PathVariable todoId: String, @Valid @RequestBody req: TodoItemReq): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val tid    = todoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val todo   = todoRepo.findById(tid).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (todo.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        todo.content = req.title
        req.dateLocal?.let {
            todo.dueDate = runCatching { LocalDate.parse(it).atStartOfDay().atOffset(ZoneOffset.UTC) }.getOrNull()
        }
        return todoToMap(todoRepo.save(todo))
    }

    @DeleteMapping("/events/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteTodo(@PathVariable todoId: String) {
        val userId = SecurityUtils.currentUserId()
        val tid    = todoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val todo   = todoRepo.findById(tid).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        if (todo.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)
        todoRepo.delete(todo)
    }

    private fun todoToMap(t: TodoItem) = mapOf(
        "event_id"    to t.todoId.toString(),
        "todo_id"     to t.todoId.toString(),
        "date_local"  to (t.dueDate?.toLocalDate()?.toString() ?: ""),
        "title"       to t.content,
        "description" to "",
        "start_time"  to "",
        "end_time"    to "",
        "source"      to "manual",
        "entry_id"    to "",
        "created_at"  to "",
        "updated_at"  to "",
        "due_date"    to (t.dueDate?.toString() ?: ""),
        "google_event_id" to t.googleEventId,
    )
}

data class TodoItemReq(
    @field:NotBlank val title: String,
    val dateLocal: String? = null,
    val description: String? = null,
    // 하위 호환 필드
    val startTime: String? = null,
    val endTime: String? = null,
)

// ── InsightController — 웰니스 그래프 ──────────────────────────────────────────
@RestController
@RequestMapping("/insight")
class InsightController(
    private val insightRepo: DailyInsightRepository,
    private val sessionRepo: ConversationSessionRepository,
) {

    @GetMapping("/graph")
    fun graph(@RequestParam(defaultValue = "week") range: String): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val days   = when (range) { "month" -> 30L; else -> 7L }
        val since  = LocalDate.now().minusDays(days)

        val sessions = sessionRepo.findByUserIdAndDateRange(userId, since, LocalDate.now())
        val points   = sessions.mapNotNull { sess ->
            val insight = insightRepo.findByUserIdAndSessionId(userId, sess.sessionId) ?: return@mapNotNull null
            val wm = insight.wellnessScores
            mapOf(
                "date"        to sess.sessionDate.toString(),
                "stability"   to (wm["stability"]   ?: 0.5),
                "achievement" to (wm["achievement"]  ?: 0.5),
                "energy"      to (wm["energy"]       ?: 0.5),
                "connection"  to (wm["connection"]   ?: 0.5),
                "joy"         to (wm["joy"]          ?: 0.5),
                "ease"        to (wm["ease"]         ?: 0.5),
                // 하위 호환
                "vitality"    to (wm["energy"]       ?: 0.5),
                "satisfaction" to (wm["joy"]         ?: 0.5),
            )
        }
        return mapOf("range" to range, "points" to points, "count" to points.size)
    }
}

// ── EventsController — 오프라인 큐 (하위 호환 유지) ──────────────────────────
@RestController
@RequestMapping("/events")
class EventsController {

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
    fun bulk(@RequestBody req: BulkReq): Map<String, Int> {
        // 새 스키마에서는 events 테이블 없음. 오프라인 큐는 무시 처리
        return mapOf("inserted" to 0, "skipped" to req.events.size)
    }
}
