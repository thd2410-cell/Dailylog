package com.dailylog.recommendation.domain.repository

import com.dailylog.recommendation.domain.model.Recommendation
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface RecommendationRepository : JpaRepository<Recommendation, Long> {
    fun findBySessionId(sessionId: Long): List<Recommendation>
    fun findByUserId(userId: UUID): List<Recommendation>
}

