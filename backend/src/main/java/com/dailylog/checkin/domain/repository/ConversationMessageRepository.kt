package com.dailylog.checkin.domain.repository

import com.dailylog.checkin.domain.model.ConversationMessage
import org.springframework.data.jpa.repository.JpaRepository

interface ConversationMessageRepository : JpaRepository<ConversationMessage, Long> {
    fun findBySessionIdOrderByCreatedAt(sessionId: Long): List<ConversationMessage>
    fun countBySessionId(sessionId: Long): Long
}

