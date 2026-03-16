package com.dailylog.checkin.domain.repository

import com.dailylog.checkin.domain.model.ConversationSession
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface ConversationSessionRepository : JpaRepository<ConversationSession, Long> {
    fun findByUserIdAndSessionDate(userId: UUID, sessionDate: LocalDate): ConversationSession?
    fun findTopByUserIdOrderBySessionDateDesc(userId: UUID): ConversationSession?

    @Query(
        """
        SELECT cs FROM ConversationSession cs
        WHERE cs.userId = :userId
          AND cs.sessionDate >= :from
          AND cs.sessionDate <= :to
        ORDER BY cs.sessionDate DESC
    """,
    )
    fun findByUserIdAndDateRange(
        @Param("userId") userId: UUID,
        @Param("from") from: LocalDate,
        @Param("to") to: LocalDate,
    ): List<ConversationSession>
}

