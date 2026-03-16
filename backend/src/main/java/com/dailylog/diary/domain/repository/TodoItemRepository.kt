package com.dailylog.diary.domain.repository

import com.dailylog.diary.domain.model.TodoItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.OffsetDateTime
import java.util.UUID

interface TodoItemRepository : JpaRepository<TodoItem, Long> {
    fun findByUserIdOrderByDueDateAsc(userId: UUID): List<TodoItem>
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): List<TodoItem>

    @Query(
        """
        SELECT t FROM TodoItem t
        WHERE t.userId = :userId
          AND t.dueDate >= :from
          AND t.dueDate < :to
        ORDER BY t.dueDate ASC
    """,
    )
    fun findByUserIdAndDateRange(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
        @Param("to") to: OffsetDateTime,
    ): List<TodoItem>
}

