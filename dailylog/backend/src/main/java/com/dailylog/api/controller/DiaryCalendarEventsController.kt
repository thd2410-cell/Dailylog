package com.dailylog.api.controller

import com.dailylog.domain.model.Event
import com.dailylog.domain.repository.DiaryEntryRepository
import com.dailylog.domain.repository.EventRepository
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.util.UUID

// ── DiaryController ────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/diary")
class DiaryController(private val diaryRepo: DiaryEntryRepository) {

    @GetMapping("/entry/today")
    fun today(): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val entry  = diaryRepo.findTopByUserIdOrderByCreatedAtDesc(userId)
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

    private fun entryToMap(e: com.dailylog.domain.model.DiaryEntry) = mapOf(
        "entry_id"       to e.entryId.toString(),
        "title"          to e.title,
        "content"        to e.content,
        "tags"           to e.tags.toList(),
        "mood_vector"    to e.moodVector,
        "highlights"     to e.highlights,
        "challenges"     to e.challenges,
        "tomorrow_action" to e.tomorrowAction,
        "created_at"     to e.createdAt.toString(),
    )
}

// ── CalendarController ────────────────────────────────────────────────────────
@RestController
@RequestMapping("/calendar")
class CalendarController(private val diaryRepo: DiaryEntryRepository) {

    @GetMapping
    fun month(@RequestParam month: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val ym     = YearMonth.parse(month)
        val from   = ym.atDay(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val to     = ym.atEndOfMonth().plusDays(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        return diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            mapOf(
                "date"        to it.createdAt.toLocalDate().toString(),
                "entry_id"    to it.entryId.toString(),
                "title"       to it.title,
                "mood_vector" to it.moodVector,
            )
        }
    }

    @GetMapping("/day")
    fun day(@RequestParam date: String): List<Map<String, Any>> {
        val userId = SecurityUtils.currentUserId()
        val d      = LocalDate.parse(date)
        val from   = d.atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        val to     = d.plusDays(1).atStartOfDay().atOffset(java.time.ZoneOffset.UTC)
        return diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            mapOf("entry_id" to it.entryId.toString(), "title" to it.title, "tags" to it.tags.toList(), "mood_vector" to it.moodVector)
        }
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
