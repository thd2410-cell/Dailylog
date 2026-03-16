package com.dailylog.recommendation.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "activity_catalog")
class ActivityCatalog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val activityId: Int = 0,
    @Column(nullable = false)
    val targetAxis: String,
    @Column(nullable = false)
    val title: String,
    val description: String? = null,
)

