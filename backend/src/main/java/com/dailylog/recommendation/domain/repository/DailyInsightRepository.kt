package com.dailylog.recommendation.domain.repository

import com.dailylog.recommendation.domain.model.DailyInsight
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface DailyInsightRepository : JpaRepository<DailyInsight, Long> {
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): DailyInsight?
    fun findTopByUserIdOrderByInsightIdDesc(userId: UUID): DailyInsight?

    @Query(
        """
        SELECT di FROM DailyInsight di
        WHERE di.userId = :userId
        ORDER BY di.insightId ASC
    """,
    )
    fun findByUserIdOrderByInsightIdAsc(@Param("userId") userId: UUID): List<DailyInsight>
}

