package com.dailylog.domain.repository

import com.dailylog.domain.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {
    fun findByUserId(userId: UUID): User?
    fun findByEmail(email: String): User?
}

interface PasswordResetTokenRepository : JpaRepository<PasswordResetToken, String>

interface UserSettingsRepository : JpaRepository<UserSettings, UUID>

interface CheckinSessionRepository : JpaRepository<CheckinSession, UUID> {
    fun findByUserIdAndDateLocal(userId: UUID, dateLocal: LocalDate): CheckinSession?
}

interface CheckinTurnRepository : JpaRepository<CheckinTurn, UUID> {
    fun findBySessionIdOrderByCreatedAt(sessionId: UUID): List<CheckinTurn>
}

interface DiaryEntryRepository : JpaRepository<DiaryEntry, UUID> {
    fun findTopByUserIdOrderByCreatedAtDesc(userId: UUID): DiaryEntry?

    @Query("""
        SELECT d FROM DiaryEntry d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
          AND d.createdAt < :to
        ORDER BY d.createdAt DESC
    """)
    fun findByUserIdAndMonth(
        @Param("userId") userId: UUID,
        @Param("from")   from: OffsetDateTime,
        @Param("to")     to:   OffsetDateTime,
    ): List<DiaryEntry>
}

interface ItemRepository : JpaRepository<Item, String> {
    fun findByIsActiveTrue(): List<Item>
    fun findByMoodTargetAndIsActiveTrue(moodTarget: String): List<Item>
}

interface RecommendationRepository : JpaRepository<Recommendation, UUID> {
    fun findTopByUserIdAndDateLocalOrderByCreatedAtDesc(userId: UUID, dateLocal: LocalDate): Recommendation?

    @Query("""
        SELECT r FROM Recommendation r
        WHERE r.userId = :userId
          AND r.dateLocal >= :since
        ORDER BY r.dateLocal DESC
    """)
    fun findRecentByUserId(
        @Param("userId") userId: UUID,
        @Param("since")  since: LocalDate,
    ): List<Recommendation>
}

interface InsightDailyRepository : JpaRepository<InsightDaily, UUID> {
    fun findByUserIdAndDateLocal(userId: UUID, dateLocal: LocalDate): InsightDaily?
}

interface EventRepository : JpaRepository<Event, UUID> {
    fun existsByEventId(eventId: UUID): Boolean

    @Query("""
        SELECT e.item_id,
               AVG((e.payload->>'rating')::float) AS avg_rating,
               COUNT(*) AS n
        FROM events e
        JOIN users u ON e.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND e.event_type = 'rating'
          AND e.timestamp >= :since
          AND e.item_id IS NOT NULL
        GROUP BY e.item_id
    """, nativeQuery = true)
    fun getSegmentRatingStats(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>

    @Query("""
        SELECT e.item_id, COUNT(*) AS completions
        FROM events e
        JOIN users u ON e.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND e.event_type = 'completion'
          AND e.timestamp >= :since
          AND e.item_id IS NOT NULL
        GROUP BY e.item_id
    """, nativeQuery = true)
    fun getSegmentCompletionStats(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>

    @Query("""
        SELECT e.item_id, COUNT(*) AS impressions
        FROM events e
        WHERE e.event_type = 'impression'
          AND e.timestamp >= :since
          AND e.item_id IS NOT NULL
        GROUP BY e.item_id
    """, nativeQuery = true)
    fun getImpressionStats(@Param("since") since: OffsetDateTime): List<Array<Any>>

    @Query("""
        SELECT CAST(de.mood_vector->>'stability' AS FLOAT),
               CAST(de.mood_vector->>'vitality'  AS FLOAT),
               CAST(de.mood_vector->>'satisfaction' AS FLOAT)
        FROM diary_entries de
        JOIN users u ON de.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND de.created_at >= :since
    """, nativeQuery = true)
    fun getSegmentMoodVectors(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>
}
