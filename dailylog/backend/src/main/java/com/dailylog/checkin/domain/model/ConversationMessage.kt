package com.dailylog.checkin.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "conversation_messages")
class ConversationMessage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val messageId: Long = 0,
    @Column(nullable = false)
    val sessionId: Long,
    @Column(nullable = false, length = 10)
    val role: String,
    @Column(nullable = false, columnDefinition = "text")
    val content: String,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

