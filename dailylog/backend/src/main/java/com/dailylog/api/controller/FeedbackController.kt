package com.dailylog.api.controller

import com.dailylog.domain.model.*
import com.dailylog.domain.repository.*
import com.dailylog.infrastructure.ai.*
import com.dailylog.infrastructure.observability.ApiMetrics
import com.dailylog.infrastructure.ratelimit.RateLimitKey
import com.dailylog.infrastructure.ratelimit.RateLimitService
import com.dailylog.infrastructure.security.SecurityUtils
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.time.Duration
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class RateReq(val recId: String, val itemId: String, val rating: Int)
data class CompleteReq(val itemId: String, val moodAfter: Map<String, Double>? = null)

@RestController
@RequestMapping("/feedback")
class FeedbackController(
    private val diaryRepo: DiaryEntryRepository,
    private val recRepo: RecommendationRepository,
    private val insightRepo: InsightDailyRepository,
    private val eventRepo: EventRepository,
    private val settingsRepo: UserSettingsRepository,
    private val userRepo: UserRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
    private val redis: StringRedisTemplate,
) {
    private val mapper = jacksonObjectMapper()
    private val CACHE_TTL = Duration.ofHours(1)
    private val NMIN = 200   // 세그먼트 최소 샘플 수

    @GetMapping("/today")
    fun feedbackToday(@RequestParam(required = false) dateLocal: String?): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val d      = dateLocal?.let { LocalDate.parse(it) } ?: LocalDate.now()

        // Redis 캐시 확인
        val cacheKey = "feedback:${userId}:${d}"
        val cached   = redis.opsForValue().get(cacheKey)
        if (cached != null) return mapper.readValue(cached, Map::class.java) as Map<String, Any>

        // Rate limit
        val rl = rateLimitService.check(userId, RateLimitKey.FEEDBACK)
        if (!rl.allowed) throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "피드백 한도 초과")

        // 오늘 일기 확인
        val entry = diaryRepo.findTopByUserIdOrderByCreatedAtDesc(userId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "오늘 작성된 일기가 없습니다")

        // 사용자 정보
        val user     = userRepo.findById(userId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val settings = settingsRepo.findById(userId).orElse(null)
        val ageGroup = user.ageGroup

        // ── Backend가 세그먼트 통계 집계 → AI Server에 전달 ──────────────────
        val since30d = OffsetDateTime.now().minusDays(30)
        val since14d = OffsetDateTime.now().minusDays(14)

        // 세그먼트 mood 분포 (percentile 계산용)
        val moodRows = eventRepo.getSegmentMoodVectors(ageGroup, since30d)
        val moodPopulation = mapOf(
            "stability"    to moodRows.mapNotNull { (it[0] as? Number)?.toDouble() },
            "vitality"     to moodRows.mapNotNull { (it[1] as? Number)?.toDouble() },
            "satisfaction" to moodRows.mapNotNull { (it[2] as? Number)?.toDouble() },
        )

        // 세그먼트 아이템 성과 통계
        val ratingRows     = eventRepo.getSegmentRatingStats(ageGroup, since14d)
        val completionRows = eventRepo.getSegmentCompletionStats(ageGroup, since14d)
        val impressionRows = eventRepo.getImpressionStats(since14d)

        val impressionMap  = impressionRows.associate { it[0].toString() to (it[1] as Number).toLong() }
        val completionMap  = completionRows.associate { it[0].toString() to (it[1] as Number).toLong() }
        val segmentStats   = ratingRows.associate { row ->
            val itemId    = row[0].toString()
            val avgRating = (row[1] as? Number)?.toDouble() ?: 3.0
            val n         = (row[2] as? Number)?.toInt() ?: 0
            val imp       = impressionMap[itemId] ?: 1L
            val cmp       = completionMap[itemId] ?: 0L
            itemId to mapOf(
                "avg_rating"      to avgRating,
                "completion_rate" to cmp.toDouble() / maxOf(imp, 1),
                "n"               to n,
            )
        }

        // 최근 추천 반응 (14일)
        val recentRecs = recRepo.findRecentByUserId(userId, d.minusDays(14)).map { rec ->
            mapOf<String, Any>(
                "items"   to rec.items,
                "chosen"  to (rec.chosenItemId ?: ""),
                "date"    to rec.dateLocal.toString(),
            )
        }

        // 사용자 제약
        val constraints = mapOf(
            "time_budget" to (settings?.timeBudgetDefault ?: 15),
            "place"       to (settings?.placePreference ?: "any"),
            "social"      to (settings?.socialPreference ?: "any"),
        )

        val aiReq = AiFeedbackReq(
            userKey                = userId.toString(),
            dateLocal              = d.toString(),
            moodVector             = entry.moodVector,
            ageGroup               = ageGroup,
            constraints            = constraints,
            recentRecs             = recentRecs,
            segmentStats           = segmentStats,           // Backend 집계값 전달
            segmentMoodPopulation  = moodPopulation,         // Backend 집계값 전달
        )

        val aiRes = try {
            aiClient.feedbackToday(aiReq)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "피드백 생성 실패")
        }

        // InsightDaily 저장
        val insightData = aiRes.insight
        if (insightRepo.findByUserIdAndDateLocal(userId, d) == null) {
            insightRepo.save(InsightDaily(
                userId    = userId,
                dateLocal = d,
                segment   = mapOf("age_group" to ageGroup),
                metric    = insightData["metric"]?.toString() ?: "general",
                percentile = (insightData["percentile"] as? Number)?.toInt() ?: 50,
                statement = insightData["statement"]?.toString() ?: "",
                sampleN   = (insightData["sample_n"] as? Number)?.toInt() ?: 0,
            ))
        }

        // Recommendation 저장
        val recItems = aiRes.recommendations.mapIndexed { i, r ->
            mapOf<String, Any>("item_id" to (r["item_id"] ?: ""), "score" to (r["score"] ?: 0), "rank" to (i+1), "reason_code" to (r["reason_code"] ?: ""))
        }
        val rec = recRepo.save(Recommendation(
            userId       = userId,
            dateLocal    = d,
            items        = recItems,
            modelVersion = aiRes.modelVersion,
            exploration  = aiRes.exploration,
        ))

        // impression 이벤트 저장
        aiRes.recommendations.forEachIndexed { i, r ->
            eventRepo.save(Event(
                eventId      = UUID.randomUUID(),
                userId       = userId,
                timestamp    = OffsetDateTime.now(),
                eventType    = "impression",
                itemId       = r["item_id"]?.toString(),
                modelVersion = aiRes.modelVersion,
                payload      = mapOf("score" to (r["score"] ?: 0), "rank" to (i+1)),
            ))
        }

        metrics.recordRecommendation(
            userId.toString(), aiRes.modelVersion,
            aiRes.recommendations.size,
            aiRes.exploration["explored"] as? Boolean ?: false,
        )

        val result = mapOf(
            "insight"         to aiRes.insight,
            "recommendations" to aiRes.recommendations,
            "rec_id"          to rec.recId.toString(),
            "exploration"     to aiRes.exploration,
            "model_version"   to aiRes.modelVersion,
        )

        // 캐시 저장 (1시간)
        redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), CACHE_TTL)
        return result
    }

    /** 추천 아이템 평점 제출 — 피드백 루프 핵심 */
    @PostMapping("/rate")
    fun rate(@RequestBody req: RateReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        require(req.rating in 1..5) { throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rating must be 1-5") }

        eventRepo.save(Event(
            eventId   = UUID.randomUUID(),
            userId    = userId,
            timestamp = OffsetDateTime.now(),
            eventType = "rating",
            itemId    = req.itemId,
            payload   = mapOf("rating" to req.rating, "rec_id" to req.recId),
        ))

        val rec = recRepo.findById(UUID.fromString(req.recId)).orElse(null)
        rec?.let { it.chosenItemId = req.itemId; recRepo.save(it) }

        return mapOf("ok" to true)
    }

    /** 아이템 완료 + 완료 후 감정 변화 수집 */
    @PostMapping("/complete")
    fun complete(@RequestBody req: CompleteReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        eventRepo.save(Event(
            eventId   = UUID.randomUUID(),
            userId    = userId,
            timestamp = OffsetDateTime.now(),
            eventType = "completion",
            itemId    = req.itemId,
            payload   = mapOf("mood_after" to (req.moodAfter ?: emptyMap<String, Double>())),
        ))
        return mapOf("ok" to true)
    }
}
