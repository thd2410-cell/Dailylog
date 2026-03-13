package com.dailylog.diary.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "diary")
class Diary(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val diaryId: Long = 0,
    @Column(nullable = false)
    val sessionId: Long,
    @Column(nullable = false)
    val userId: UUID,
    @Column(nullable = false)
    var title: String,
    @Column(columnDefinition = "text")
    var body: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    var tags: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON)
    var highlights: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON)
    var challenges: List<String> = emptyList(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime? = null,
)

