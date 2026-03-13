package com.dailylog.domain.repository

import com.dailylog.domain.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {
    fun findByUsername(username: String): User?
}

interface CommonCodeRepository : JpaRepository<CommonCode, String> {
    fun findByGroupCode(groupCode: String): List<CommonCode>
}

interface UserInterestRepository : JpaRepository<UserInterest, Long> {
    fun findByUserId(userId: UUID): List<UserInterest>
    @Modifying @Transactional
    @Query("DELETE FROM UserInterest ui WHERE ui.userId = :userId")
    fun deleteByUserId(@Param("userId") userId: UUID)
}

interface UserPurposeRepository : JpaRepository<UserPurpose, Long> {
    fun findByUserId(userId: UUID): List<UserPurpose>
    @Modifying @Transactional
    @Query("DELETE FROM UserPurpose up WHERE up.userId = :userId")
    fun deleteByUserId(@Param("userId") userId: UUID)
}

interface ConversationSessionRepository : JpaRepository<ConversationSession, Long> {
    fun findByUserIdAndSessionDate(userId: UUID, sessionDate: LocalDate): ConversationSession?
    fun findTopByUserIdOrderBySessionDateDesc(userId: UUID): ConversationSession?

    @Query("""
        SELECT cs FROM ConversationSession cs
        WHERE cs.userId = :userId
          AND cs.sessionDate >= :from
          AND cs.sessionDate <= :to
        ORDER BY cs.sessionDate DESC
    """)
    fun findByUserIdAndDateRange(
        @Param("userId") userId: UUID,
        @Param("from") from: LocalDate,
        @Param("to") to: LocalDate,
    ): List<ConversationSession>
}

interface ConversationMessageRepository : JpaRepository<ConversationMessage, Long> {
    fun findBySessionIdOrderByCreatedAt(sessionId: Long): List<ConversationMessage>
    fun countBySessionId(sessionId: Long): Long
}

interface ActivityCatalogRepository : JpaRepository<ActivityCatalog, Int> {
    fun findByTargetAxis(targetAxis: String): List<ActivityCatalog>
}

interface DiaryRepository : JpaRepository<Diary, Long> {
    fun findTopByUserIdOrderByCreatedAtDesc(userId: UUID): Diary?
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): Diary?

    @Query("""
        SELECT d FROM Diary d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
          AND d.createdAt < :to
        ORDER BY d.createdAt DESC
    """)
    fun findByUserIdAndMonth(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
        @Param("to") to: OffsetDateTime,
    ): List<Diary>

    @Query("""
        SELECT d FROM Diary d
        WHERE d.userId = :userId
          AND d.createdAt >= :from
        ORDER BY d.createdAt ASC
    """)
    fun findByUserIdSince(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
    ): List<Diary>
}

interface DiaryPhotoRepository : JpaRepository<DiaryPhoto, Long> {
    fun findByDiaryIdOrderByDisplayOrder(diaryId: Long): List<DiaryPhoto>
    @Modifying @Transactional
    @Query("DELETE FROM DiaryPhoto dp WHERE dp.diaryId = :diaryId")
    fun deleteByDiaryId(@Param("diaryId") diaryId: Long)
}

interface TodoItemRepository : JpaRepository<TodoItem, Long> {
    fun findByUserIdOrderByDueDateAsc(userId: UUID): List<TodoItem>
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): List<TodoItem>

    @Query("""
        SELECT t FROM TodoItem t
        WHERE t.userId = :userId
          AND t.dueDate >= :from
          AND t.dueDate < :to
        ORDER BY t.dueDate ASC
    """)
    fun findByUserIdAndDateRange(
        @Param("userId") userId: UUID,
        @Param("from") from: OffsetDateTime,
        @Param("to") to: OffsetDateTime,
    ): List<TodoItem>
}

interface BanditStatRepository : JpaRepository<BanditStat, Long> {
    fun findBySelectedAxisAndActivityId(selectedAxis: String, activityId: Int): BanditStat?
    fun findBySelectedAxis(selectedAxis: String): List<BanditStat>
}

interface DailyInsightRepository : JpaRepository<DailyInsight, Long> {
    fun findByUserIdAndSessionId(userId: UUID, sessionId: Long): DailyInsight?
    fun findTopByUserIdOrderByInsightIdDesc(userId: UUID): DailyInsight?

    @Query("""
        SELECT di FROM DailyInsight di
        WHERE di.userId = :userId
        ORDER BY di.insightId ASC
    """)
    fun findByUserIdOrderByInsightIdAsc(@Param("userId") userId: UUID): List<DailyInsight>
}

interface RecommendationRepository : JpaRepository<Recommendation, Long> {
    fun findBySessionId(sessionId: Long): List<Recommendation>
    fun findByUserId(userId: UUID): List<Recommendation>
}
