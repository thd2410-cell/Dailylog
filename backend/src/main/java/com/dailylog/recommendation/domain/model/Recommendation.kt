package com.dailylog.recommendation.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "recommendations")
class Recommendation(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val recId: Long = 0,
    @Column(nullable = false)
    val userId: UUID,
    @Column(nullable = false)
    val sessionId: Long,
    @Column(nullable = false)
    val activityId: Int,
    var feedbackScore: Int? = null,
    var isSuccess: Boolean? = null,
)

