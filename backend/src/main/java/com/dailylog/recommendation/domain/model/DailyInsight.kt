package com.dailylog.recommendation.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.util.UUID

@Entity
@Table(name = "daily_insights")
class DailyInsight(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val insightId: Long = 0,
    @Column(nullable = false)
    val sessionId: Long,
    @Column(nullable = false)
    val userId: UUID,
    @JdbcTypeCode(SqlTypes.JSON)
    var ekmanEmotions: Map<String, Double> = emptyMap(),
    @JdbcTypeCode(SqlTypes.JSON)
    var wellnessScores: Map<String, Double> = emptyMap(),
    @Column(nullable = false)
    var selectedAxis: String = "stability",
)

