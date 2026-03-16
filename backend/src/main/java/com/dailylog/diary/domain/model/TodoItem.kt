package com.dailylog.diary.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "todo_items")
class TodoItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val todoId: Long = 0,
    @Column(nullable = false)
    val userId: UUID,
    @Column(nullable = false)
    val sessionId: Long,
    @Column(nullable = false)
    var content: String,
    var dueDate: OffsetDateTime? = null,
    var googleEventId: String = "",
)

