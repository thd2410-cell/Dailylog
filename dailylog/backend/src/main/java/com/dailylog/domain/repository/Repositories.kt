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
    fun findByUsername(username: String): User?
}

interface PasswordResetTokenRepository : JpaRepository<PasswordResetToken, String>

interface UserSettingsRepository : JpaRepository<UserSettings, UUID>

// us-f-005
interface FcmTokenRepository : JpaRepository<FcmToken, UUID> {
    fun findByUserIdAndIsActiveTrue(userId: UUID): List<FcmToken>
    fun findByToken(token: String): FcmToken?
}

interface CheckinSessionRepository : JpaRepository<CheckinSession, UUID> {
    fun findByUserIdAndDateLocal(userId: UUID, dateLocal: LocalDate): CheckinSession?
}

interface CheckinTurnRepository : JpaRepository<CheckinTurn, UUID> {
    fun findBySessionIdOrderByCreatedAt(sessionId: UUID): List<CheckinTurn>
}

// ci-f-001
interface DailyRatingRepository : JpaRepository<DailyRating, UUID> {
    fun findByUserIdAndDateLocal(userId: UUID, dateLocal: LocalDate): DailyRating?
}

interface DiaryEntryRepository : JpaRepository<DiaryEntry, UUID> {
    fun findTopByUserIdAndIsArchivedFalseOrderByCreatedAtDesc(userId: UUID): DiaryEntry?
    fun findTopByUserIdOrderByCreatedAtDesc(userId: UUID): DiaryEntry?

    @Query("""
        SELECT d FROM DiaryEntry d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
          AND d.createdAt < :to
          AND d.isArchived = false
        ORDER BY d.createdAt DESC
    """)
    fun findByUserIdAndMonth(
        @Param("userId") userId: UUID,
        @Param("from")   from: OffsetDateTime,
        @Param("to")     to:   OffsetDateTime,
    ): List<DiaryEntry>

    @Query("""
        SELECT d FROM DiaryEntry d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
          AND d.isArchived = false
        ORDER BY d.createdAt ASC
    """)
    fun findByUserIdSince(
        @Param("userId") userId: UUID,
        @Param("from")   from: OffsetDateTime,
    ): List<DiaryEntry>
}

// di-f-002
interface DiaryPhotoRepository : JpaRepository<DiaryPhoto, UUID> {
    fun findByEntryIdOrderBySortOrder(entryId: UUID): List<DiaryPhoto>
    fun deleteByEntryId(entryId: UUID)
}

// CalendarEvent CRUD
interface CalendarEventRepository : JpaRepository<CalendarEvent, UUID> {
    fun findByUserIdAndDateLocalOrderByStartTimeAsc(userId: UUID, dateLocal: LocalDate): List<CalendarEvent>

    @Query("""
        SELECT c FROM CalendarEvent c
        WHERE c.userId = :userId
          AND c.dateLocal >= :from
          AND c.dateLocal <= :to
        ORDER BY c.dateLocal ASC, c.startTime ASC NULLS LAST
    """)
    fun findByUserIdAndDateRange(
        @Param("userId") userId: UUID,
        @Param("from")   from: LocalDate,
        @Param("to")     to: LocalDate,
    ): List<CalendarEvent>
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

interface RecItemRepository : JpaRepository<RecItem, UUID> {
    fun findByRecId(recId: UUID): List<RecItem>
    fun findByItemIdAndRatedIsNotNull(itemId: String): List<RecItem>

    @Query("""
        SELECT ri.item_id,
               AVG(ri.rated)   AS avg_rating,
               COUNT(*)        AS n
        FROM rec_items ri
        JOIN recommendations r ON ri.rec_id = r.rec_id
        JOIN users u ON r.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND ri.rated IS NOT NULL
          AND ri.created_at >= :since
        GROUP BY ri.item_id
    """, nativeQuery = true)
    fun getSegmentRatingStatsByRecItems(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>

    @Query("""
        SELECT ri.item_id, COUNT(*) AS completions
        FROM rec_items ri
        JOIN recommendations r ON ri.rec_id = r.rec_id
        JOIN users u ON r.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND ri.completed = true
          AND ri.created_at >= :since
        GROUP BY ri.item_id
    """, nativeQuery = true)
    fun getSegmentCompletionStatsByRecItems(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>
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

    // 6축 웰니스 기반 세그먼트 분포
    @Query("""
        SELECT
            CAST(de.wellness_metrics->>'stability'   AS FLOAT),
            CAST(de.wellness_metrics->>'achievement' AS FLOAT),
            CAST(de.wellness_metrics->>'energy'      AS FLOAT),
            CAST(de.wellness_metrics->>'connection'  AS FLOAT),
            CAST(de.wellness_metrics->>'joy'         AS FLOAT),
            CAST(de.wellness_metrics->>'ease'        AS FLOAT)
        FROM diary_entries de
        JOIN users u ON de.user_id = u.user_id
        WHERE u.age_group = :ageGroup
          AND de.created_at >= :since
          AND de.wellness_metrics != '{}'::jsonb
    """, nativeQuery = true)
    fun getSegmentWellnessVectors(
        @Param("ageGroup") ageGroup: String,
        @Param("since") since: OffsetDateTime,
    ): List<Array<Any>>

    // 하위 호환: 3축 mood_vector (wellness_metrics 없는 레거시 데이터)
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
