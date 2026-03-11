package com.dailylog.domain.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

// ── User ──────────────────────────────────────────────────────────────────────
@Entity @Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val userId: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    @Column(nullable = false) var ageGroup: String,
    var gender: String? = null,
    var locale: String = "ko-KR",
    @Column(unique = true) var email: String? = null,
    var passwordHash: String? = null,
    var nickname: String? = null,
)

@Entity @Table(name = "password_reset_tokens")
class PasswordResetToken(
    @Id val token: String,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val expiresAt: OffsetDateTime,
    var used: Boolean = false,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

@Entity @Table(name = "user_settings")
class UserSettings(
    @Id val userId: UUID,
    val timeBudgetDefault: Int = 15,
    val placePreference: String = "any",
    val socialPreference: String = "any",
    val serverStoreRawDiary: Boolean = true,
    val localRagEnabled: Boolean = true,
)

// ── CheckinSession ────────────────────────────────────────────────────────────
@Entity @Table(name = "checkin_sessions")
class CheckinSession(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val sessionId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val dateLocal: LocalDate,
    @Column(nullable = false) var status: String = "active",
    var turnCount: Int = 0,
    val turnLimit: Int = 7,
    @JdbcTypeCode(SqlTypes.JSON)
    var filledSlots: Map<String, Any> = emptyMap(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

@Entity @Table(name = "checkin_turns")
class CheckinTurn(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val turnId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val sessionId: UUID,
    @Column(nullable = false) val slot: String,
    @Column(nullable = false) val questionText: String,
    @JdbcTypeCode(SqlTypes.JSON)
    val answerPayload: Map<String, Any>,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── DiaryEntry ────────────────────────────────────────────────────────────────
@Entity @Table(name = "diary_entries")
class DiaryEntry(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val entryId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    val sessionId: UUID? = null,
    @Column(nullable = false) val title: String,
    @Column(columnDefinition = "text", nullable = false) val content: String,
    @JdbcTypeCode(SqlTypes.JSON) val highlights: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) val challenges: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) val tomorrowAction: Map<String, Any> = emptyMap(),
    @Column(columnDefinition = "text[]") val tags: Array<String> = emptyArray(),
    @JdbcTypeCode(SqlTypes.JSON) val moodVector: Map<String, Double>,  // stability/vitality/satisfaction
    val modelVersion: String = "diary-v1",
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── Item ──────────────────────────────────────────────────────────────────────
@Entity @Table(name = "items")
class Item(
    @Id val itemId: String,
    val title: String,
    val description: String? = null,
    val category: String,
    val durationBucket: Int,
    val place: String = "any",
    val social: String = "solo",
    val intensity: String = "low",
    val moodTarget: String,
    val isActive: Boolean = true,
)

// ── Recommendation ────────────────────────────────────────────────────────────
@Entity @Table(name = "recommendations")
class Recommendation(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val recId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val dateLocal: LocalDate,
    @JdbcTypeCode(SqlTypes.JSON)
    val items: List<Map<String, Any>>,   // [{item_id, score, rank, reason_code}]
    var chosenItemId: String? = null,
    val modelVersion: String = "recsys-v1",
    @JdbcTypeCode(SqlTypes.JSON) val exploration: Map<String, Any> = emptyMap(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── InsightDaily ──────────────────────────────────────────────────────────────
@Entity @Table(name = "insights_daily")
class InsightDaily(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val dateLocal: LocalDate,
    @JdbcTypeCode(SqlTypes.JSON) val segment: Map<String, Any>,
    val metric: String,
    val percentile: Int,
    val statement: String,
    @Column(name = "sample_n") val sampleN: Int,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── Event ─────────────────────────────────────────────────────────────────────
@Entity @Table(name = "events")
class Event(
    @Id val eventId: UUID,              // idempotency key
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val timestamp: OffsetDateTime,
    @Column(nullable = false) val eventType: String,
    val modelVersion: String? = null,
    val itemId: String? = null,
    @JdbcTypeCode(SqlTypes.JSON) val payload: Map<String, Any> = emptyMap(),
)
