package com.dailylog.diary.application

import org.springframework.stereotype.Service

data class EventBulkItem(
    val idempotencyKey: String,
    val timestamp: String,
    val eventType: String,
    val itemId: String?,
    val modelVersion: String?,
    val payload: Map<String, Any>,
)

data class BulkEventsCommand(val events: List<EventBulkItem>)

@Service
class EventService {
    fun bulk(command: BulkEventsCommand): Map<String, Int> {
        return mapOf("inserted" to 0, "skipped" to command.events.size)
    }
}

