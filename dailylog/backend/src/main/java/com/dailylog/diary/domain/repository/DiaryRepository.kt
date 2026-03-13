package com.dailylog.diary.domain.repository

import com.dailylog.diary.domain.model.Diary
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.OffsetDateTime
import java.util.UUID

interface DiaryRepository : JpaRepository<Diary, Long> {
    fun findTopByUserIdOrderByCreatedAtDesc(userId: UUID): Diary?
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): Diary?

    @Query(
        """
        SELECT d FROM Diary d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
          AND d.createdAt < :to
        ORDER BY d.createdAt DESC
    """,
    )
    fun findByUserIdAndMonth(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
        @Param("to") to: OffsetDateTime,
    ): List<Diary>

    @Query(
        """
        SELECT d FROM Diary d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
        ORDER BY d.createdAt ASC
    """,
    )
    fun findByUserIdSince(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
    ): List<Diary>
}

