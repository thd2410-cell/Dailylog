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
    @Column(unique = true, nullable = false) var username: String,
    @Column(nullable = false) var passwordHash: String,
    @Column(nullable = false) var nickname: String,
    @Column(nullable = false) var name: String,
    var birthDate: LocalDate? = null,
    @Column(nullable = false) var gender: String = "OTHER",
    var job: String? = null,
    var region: String? = null,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
    var isActive: Boolean = true,
)

// ── CommonCode ────────────────────────────────────────────────────────────────
@Entity @Table(name = "common_codes")
class CommonCode(
    @Id val codeId: String,
    @Column(nullable = false) val groupCode: String,
    @Column(nullable = false) val codeName: String,
    val sortOrder: Int? = null,
    var isUse: Boolean = true,
)

// ── UserInterest ──────────────────────────────────────────────────────────────
@Entity @Table(name = "user_interests")
class UserInterest(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userInterestId: Long = 0,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val codeId: String,
)

// ── UserPurpose ───────────────────────────────────────────────────────────────
@Entity @Table(name = "user_purposes")
class UserPurpose(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userPurposeId: Long = 0,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val codeId: String,
)

// ── ConversationSession ───────────────────────────────────────────────────────
@Entity @Table(name = "conversation_sessions")
class ConversationSession(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val sessionId: Long = 0,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val sessionDate: LocalDate,
    @JdbcTypeCode(SqlTypes.JSON) var slotStatusJson: Map<String, Any> = emptyMap(),
    var isCompleted: Boolean = false,
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── ConversationMessage ───────────────────────────────────────────────────────
@Entity @Table(name = "conversation_messages")
class ConversationMessage(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val messageId: Long = 0,
    @Column(nullable = false) val sessionId: Long,
    @Column(nullable = false, length = 10) val role: String,   // "user" | "assistant"
    @Column(nullable = false, columnDefinition = "text") val content: String,
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
)

// ── ActivityCatalog ───────────────────────────────────────────────────────────
@Entity @Table(name = "activity_catalog")
class ActivityCatalog(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val activityId: Int = 0,
    @Column(nullable = false) val targetAxis: String,
    @Column(nullable = false) val title: String,
    val description: String? = null,
)

// ── Diary ─────────────────────────────────────────────────────────────────────
@Entity @Table(name = "diary")
class Diary(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val diaryId: Long = 0,
    @Column(nullable = false) val sessionId: Long,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) var title: String,
    @Column(columnDefinition = "text") var body: String? = null,
    @JdbcTypeCode(SqlTypes.JSON) var tags: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) var highlights: List<String> = emptyList(),
    @JdbcTypeCode(SqlTypes.JSON) var challenges: List<String> = emptyList(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    var updatedAt: OffsetDateTime? = null,
)

// ── DiaryPhoto ────────────────────────────────────────────────────────────────
@Entity @Table(name = "diary_photo")
class DiaryPhoto(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val photoId: Long = 0,
    @Column(nullable = false) val diaryId: Long,
    @Column(nullable = false) var imageUrl: String,
    var displayOrder: Int = 0,
    val uploadedAt: OffsetDateTime = OffsetDateTime.now(),
    var width: Int? = null,
    var height: Int? = null,
    var fileSize: Long? = null,
)

// ── TodoItem ──────────────────────────────────────────────────────────────────
@Entity @Table(name = "todo_items")
class TodoItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val todoId: Long = 0,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val sessionId: Long,
    @Column(nullable = false) var content: String,
    var dueDate: OffsetDateTime? = null,
    var googleEventId: String = "",
)

// ── BanditStat ────────────────────────────────────────────────────────────────
@Entity @Table(name = "bandit_stats")
class BanditStat(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val statId: Long = 0,
    @Column(nullable = false) val selectedAxis: String,
    @Column(nullable = false) val activityId: Int,
    var successCount: Int = 1,
    var failureCount: Int = 1,
)

// ── DailyInsight ──────────────────────────────────────────────────────────────
@Entity @Table(name = "daily_insights")
class DailyInsight(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val insightId: Long = 0,
    @Column(nullable = false) val sessionId: Long,
    @Column(nullable = false) val userId: UUID,
    @JdbcTypeCode(SqlTypes.JSON) var ekmanEmotions: Map<String, Double> = emptyMap(),
    @JdbcTypeCode(SqlTypes.JSON) var wellnessScores: Map<String, Double> = emptyMap(),
    @Column(nullable = false) var selectedAxis: String = "stability",
)

// ── Recommendation ────────────────────────────────────────────────────────────
@Entity @Table(name = "recommendations")
class Recommendation(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val recId: Long = 0,
    @Column(nullable = false) val userId: UUID,
    @Column(nullable = false) val sessionId: Long,
    @Column(nullable = false) val activityId: Int,
    var feedbackScore: Int? = null,
    var isSuccess: Boolean? = null,
)
