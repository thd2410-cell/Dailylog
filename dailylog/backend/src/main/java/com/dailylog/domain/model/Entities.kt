package com.dailylog.domain.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDate
import java.time.LocalTime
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
    // 확장 필드
    @Column(unique = true) var username: String? = null,
    var name: String? = null,
    var birthday: LocalDate? = null,
    var job: String? = null,
    var region: String? = null,
    var privacyConsented: Boolean = false,
    // us-f-003: 온보딩
    @Column(columnDefinition = "text[]") var purposes: Array<String> = emptyArray(),
    @Column(columnDefinition = "text[]") var interests: Array<String> = emptyArray(),
    var onboardingDone: Boolean = false,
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

// us-f-005: FCM 토큰 ──────────────────────────────────────────────────────────
@Entity @Table(name = "fcm_tokens")
class FcmToken(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) var token: String,
    var deviceId: String? = null,
    var isActive: Boolean = true,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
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

// ci-f-001: 전날 성과 체크 ────────────────────────────────────────────────────
@Entity @Table(name = "daily_ratings")
class DailyRating(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val dateLocal: LocalDate,
    @Column(nullable = false) val rating: Int,   // 0–10
    val comment: String? = null,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── DiaryEntry ────────────────────────────────────────────────────────────────
@Entity @Table(name = "diary_entries")
class DiaryEntry(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val entryId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    val sessionId: UUID? = null,
    @Column(nullable = false) var title: String,
    @Column(columnDefinition = "text", nullable = false) var content: String,
    @JdbcTypeCode(SqlTypes.JSON) var highlights: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) var challenges: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) var tomorrowAction: Map<String, Any> = emptyMap(),
    @Column(columnDefinition = "text[]") var tags: Array<String> = emptyArray(),
    // 하위 호환 3축 (legacy)
    @JdbcTypeCode(SqlTypes.JSON) val moodVector: Map<String, Double> = emptyMap(),
    // 7 Ekman 감정
    var dominantEmotion: String? = null,
    @JdbcTypeCode(SqlTypes.JSON) var ekmanEmotions: Map<String, Double> = emptyMap(),
    // 6축 웰니스
    @JdbcTypeCode(SqlTypes.JSON) var wellnessMetrics: Map<String, Double> = emptyMap(),
    val modelVersion: String = "diary-v2",
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    // di-f-003
    var isArchived: Boolean = false,
    var updatedAt: OffsetDateTime? = null,
)

// di-f-002: 일기 사진 ──────────────────────────────────────────────────────────
@Entity @Table(name = "diary_photos")
class DiaryPhoto(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val photoId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val entryId: UUID,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) var url: String,
    var sortOrder: Int = 0,
    @JdbcTypeCode(SqlTypes.JSON) var metadata: Map<String, Any> = emptyMap(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── CalendarEvent ─────────────────────────────────────────────────────────────
@Entity @Table(name = "calendar_events")
class CalendarEvent(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val eventId: UUID = UUID.randomUUID(),
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) var dateLocal: LocalDate,
    @Column(nullable = false) var title: String,
    var description: String? = null,
    var startTime: LocalTime? = null,
    var endTime: LocalTime? = null,
    var source: String = "manual",   // "manual" | "ai_auto"
    var entryId: UUID? = null,       // 연결된 일기 (AI 자동 생성 시)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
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
    val items: List<Map<String, Any>>,
    var chosenItemId: String? = null,
    val modelVersion: String = "recsys-v3",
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
    // 6축 웰니스 percentile 맵 {"stability":72, "achievement":45, ...}
    @JdbcTypeCode(SqlTypes.JSON) val wellnessPct: Map<String, Int> = emptyMap(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── RecItem (추천 아이템 개별 추적) ───────────────────────────────────────────
@Entity @Table(name = "rec_items")
class RecItem(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) val recId: UUID,
    @Column(nullable = false) val itemId: String,
    val score: Double = 0.0,
    val rank: Int,
    val reasonCode: String? = null,
    val strategyHint: String? = null,
    var rated: Int? = null,
    var completed: Boolean = false,
    var completedAt: OffsetDateTime? = null,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── Event ─────────────────────────────────────────────────────────────────────
@Entity @Table(name = "events")
class Event(
    @Id val eventId: UUID,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val timestamp: OffsetDateTime,
    @Column(nullable = false) val eventType: String,
    val modelVersion: String? = null,
    val itemId: String? = null,
    @JdbcTypeCode(SqlTypes.JSON) val payload: Map<String, Any> = emptyMap(),
)
