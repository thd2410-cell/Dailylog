package com.dailylog.auth.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "user_interests")
class UserInterest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userInterestId: Long = 0,
    @Column(nullable = false)
    val userId: UUID,
    @Column(nullable = false)
    val codeId: String,
)

