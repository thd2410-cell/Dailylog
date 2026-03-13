package com.dailylog.diary.api

import com.dailylog.diary.application.BulkEventsCommand
import com.dailylog.diary.application.EventBulkItem
import com.dailylog.diary.application.EventService
import jakarta.validation.constraints.NotBlank
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class TodoItemReq(
    @field:NotBlank val title: String,
    val dateLocal: String? = null,
    val description: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
)

@RestController
@RequestMapping("/events")
class EventsController(
    private val eventService: EventService,
) {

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
    fun bulk(@RequestBody req: BulkReq): Map<String, Int> =
        eventService.bulk(
            BulkEventsCommand(
                req.events.map {
                    EventBulkItem(
                        idempotencyKey = it.idempotencyKey,
                        timestamp = it.timestamp,
                        eventType = it.eventType,
                        itemId = it.itemId,
                        modelVersion = it.modelVersion,
                        payload = it.payload,
                    )
                },
            ),
        )
}

