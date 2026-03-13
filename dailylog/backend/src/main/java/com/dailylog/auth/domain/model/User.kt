package com.dailylog.auth.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val userId: UUID = UUID.randomUUID(),
    @Column(unique = true, nullable = false)
    var username: String,
    @Column(nullable = false)
    var passwordHash: String,
    @Column(nullable = false)
    var nickname: String,
    @Column(nullable = false)
    var name: String,
    var birthDate: LocalDate? = null,
    @Column(nullable = false)
    var gender: String = "OTHER",
    var job: String? = null,
    var region: String? = null,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
    var isActive: Boolean = true,
)

