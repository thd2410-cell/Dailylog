package com.dailylog.recommendation.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "bandit_stats")
class BanditStat(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val statId: Long = 0,
    @Column(nullable = false)
    val selectedAxis: String,
    @Column(nullable = false)
    val activityId: Int,
    var successCount: Int = 1,
    var failureCount: Int = 1,
)

