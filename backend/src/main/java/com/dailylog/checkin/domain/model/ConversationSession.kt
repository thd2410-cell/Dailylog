package com.dailylog.checkin.domain.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "conversation_sessions")
class ConversationSession(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val sessionId: Long = 0,
    val userId: UUID,
    val sessionDate: LocalDate,
    @JdbcTypeCode(SqlTypes.JSON)
    var slotStatusJson: Map<String, Any> = emptyMap(),
    var isCompleted: Boolean = false,
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
)

