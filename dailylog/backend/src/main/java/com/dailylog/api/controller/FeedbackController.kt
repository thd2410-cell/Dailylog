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
    private val recItemRepo: RecItemRepository,
    private val insightRepo: InsightDailyRepository,
    private val eventRepo: EventRepository,
    private val settingsRepo: UserSettingsRepository,
    private val userRepo: UserRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
    private val redis: StringRedisTemplate,
) {
    private val mapper   = jacksonObjectMapper()
    private val CACHE_TTL = Duration.ofHours(1)

    @GetMapping("/today")
    fun feedbackToday(@RequestParam(required = false) dateLocal: String?): Map<String, Any> {
        val userId = SecurityUtils.currentUserId()
        val d      = dateLocal?.let { LocalDate.parse(it) } ?: LocalDate.now()

        // Redis 캐시
        val cacheKey = "feedback:${userId}:${d}"
        val cached   = redis.opsForValue().get(cacheKey)
        if (cached != null) return mapper.readValue(cached, Map::class.java) as Map<String, Any>

        val rl = rateLimitService.check(userId, RateLimitKey.FEEDBACK)
        if (!rl.allowed) throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "피드백 한도 초과")

        val entry = diaryRepo.findTopByUserIdAndIsArchivedFalseOrderByCreatedAtDesc(userId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "오늘 작성된 일기가 없습니다")

        val user     = userRepo.findById(userId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val settings = settingsRepo.findById(userId).orElse(null)
        val ageGroup = user.ageGroup

        val since30d = OffsetDateTime.now().minusDays(30)
        val since14d = OffsetDateTime.now().minusDays(14)

        // 6축 웰니스 세그먼트 분포
        val wellnessRows = eventRepo.getSegmentWellnessVectors(ageGroup, since30d)
        val wellnessPopulation = if (wellnessRows.isNotEmpty()) {
            mapOf(
                "stability"   to wellnessRows.mapNotNull { (it[0] as? Number)?.toDouble() },
                "achievement" to wellnessRows.mapNotNull { (it[1] as? Number)?.toDouble() },
                "energy"      to wellnessRows.mapNotNull { (it[2] as? Number)?.toDouble() },
                "connection"  to wellnessRows.mapNotNull { (it[3] as? Number)?.toDouble() },
                "joy"         to wellnessRows.mapNotNull { (it[4] as? Number)?.toDouble() },
                "ease"        to wellnessRows.mapNotNull { (it[5] as? Number)?.toDouble() },
            )
        } else {
            // 하위 호환: 3축 mood_vector 분포
            val moodRows = eventRepo.getSegmentMoodVectors(ageGroup, since30d)
            fun norm(v: Double) = ((v + 1.0) / 2.0).coerceIn(0.0, 1.0)
            val stabilityPop    = moodRows.mapNotNull { (it[0] as? Number)?.toDouble()?.let { v -> norm(v) } }
            val vitPop          = moodRows.mapNotNull { (it[1] as? Number)?.toDouble()?.let { v -> norm(v) } }
            val satPop          = moodRows.mapNotNull { (it[2] as? Number)?.toDouble()?.let { v -> norm(v) } }
            mapOf(
                "stability"   to stabilityPop,
                "achievement" to satPop,
                "energy"      to vitPop,
                "connection"  to emptyList<Double>(),
                "joy"         to satPop,
                "ease"        to stabilityPop,
            )
        }

        // 세그먼트 아이템 성과
        val ratingRows     = eventRepo.getSegmentRatingStats(ageGroup, since14d)
        val completionRows = eventRepo.getSegmentCompletionStats(ageGroup, since14d)
        val impressionRows = eventRepo.getImpressionStats(since14d)

        val impressionMap = impressionRows.associate { it[0].toString() to (it[1] as Number).toLong() }
        val completionMap = completionRows.associate { it[0].toString() to (it[1] as Number).toLong() }
        val segmentStats  = ratingRows.associate { row ->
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

        val recentRecs = recRepo.findRecentByUserId(userId, d.minusDays(14)).map { rec ->
            mapOf<String, Any>(
                "items"  to rec.items,
                "chosen" to (rec.chosenItemId ?: ""),
                "date"   to rec.dateLocal.toString(),
            )
        }

        val constraints = mapOf(
            "time_budget" to (settings?.timeBudgetDefault ?: 15),
            "place"       to (settings?.placePreference ?: "any"),
            "social"      to (settings?.socialPreference ?: "any"),
        )

        // wellness_metrics 결정 (6축 우선, 없으면 3축에서 변환)
        val wellnessMetrics = entry.wellnessMetrics.ifEmpty {
            val mv = entry.moodVector
            fun norm(v: Double) = ((v + 1.0) / 2.0).coerceIn(0.0, 1.0)
            mapOf(
                "stability"   to norm(mv["stability"] ?: 0.0),
                "achievement" to norm(mv["satisfaction"] ?: 0.0),
                "energy"      to norm(mv["vitality"] ?: 0.0),
                "connection"  to 0.5,
                "joy"         to norm(mv["satisfaction"] ?: 0.0),
                "ease"        to norm(mv["stability"] ?: 0.0),
            )
        }

        val aiReq = AiFeedbackReq(
            userKey               = userId.toString(),
            dateLocal             = d.toString(),
            moodVector            = entry.moodVector,
            wellnessMetrics       = wellnessMetrics,
            ageGroup              = ageGroup,
            constraints           = constraints,
            recentRecs            = recentRecs,
            segmentStats          = segmentStats,
            segmentMoodPopulation = wellnessPopulation,
        )

        val aiRes = try {
            aiClient.feedbackToday(aiReq)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "피드백 생성 실패")
        }

        // InsightDaily 저장 (6축 wellness_pct 포함)
        val insightData = aiRes.insight
        @Suppress("UNCHECKED_CAST")
        val wellnessPct = (insightData["wellness_pct"] as? Map<String, Any>)
            ?.mapValues { (it.value as? Number)?.toInt() ?: 50 } ?: emptyMap()

        if (insightRepo.findByUserIdAndDateLocal(userId, d) == null) {
            insightRepo.save(InsightDaily(
                userId      = userId,
                dateLocal   = d,
                segment     = mapOf("age_group" to ageGroup),
                metric      = insightData["metric"]?.toString() ?: "general",
                percentile  = (insightData["percentile"] as? Number)?.toInt() ?: 50,
                statement   = insightData["statement"]?.toString() ?: "",
                sampleN     = (insightData["sample_n"] as? Number)?.toInt() ?: 0,
                wellnessPct = wellnessPct,
            ))
        }

        // Recommendation 저장 (3개) — JSONB 배열 유지 (하위 호환)
        val recItems = aiRes.recommendations.mapIndexed { i, r ->
            mapOf<String, Any>(
                "item_id"      to (r["item_id"] ?: ""),
                "score"        to (r["score"] ?: 0),
                "rank"         to (i + 1),
                "reason_code"  to (r["reason_code"] ?: ""),
                "strategy_hint" to (r["strategy_hint"] ?: ""),
            )
        }
        val rec = recRepo.save(Recommendation(
            userId       = userId,
            dateLocal    = d,
            items        = recItems,
            modelVersion = aiRes.modelVersion,
            exploration  = aiRes.exploration,
        ))

        // rec_items 개별 행 저장 (쿼리 분석용)
        aiRes.recommendations.forEachIndexed { i, r ->
            recItemRepo.save(RecItem(
                recId        = rec.recId,
                itemId       = r["item_id"]?.toString() ?: "",
                score        = (r["score"] as? Number)?.toDouble() ?: 0.0,
                rank         = i + 1,
                reasonCode   = r["reason_code"]?.toString(),
                strategyHint = r["strategy_hint"]?.toString(),
            ))
        }

        // impression 이벤트
        aiRes.recommendations.forEachIndexed { i, r ->
            eventRepo.save(Event(
                eventId      = UUID.randomUUID(),
                userId       = userId,
                timestamp    = OffsetDateTime.now(),
                eventType    = "impression",
                itemId       = r["item_id"]?.toString(),
                modelVersion = aiRes.modelVersion,
                payload      = mapOf("score" to (r["score"] ?: 0), "rank" to (i + 1)),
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
            "wellness_metrics" to wellnessMetrics,
        )

        redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), CACHE_TTL)
        return result
    }

    /** 추천 아이템 평점 제출 */
    @PostMapping("/rate")
    fun rate(@RequestBody req: RateReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        if (req.rating !in 1..5) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rating must be 1-5")

        // events 로그
        eventRepo.save(Event(
            eventId   = UUID.randomUUID(),
            userId    = userId,
            timestamp = OffsetDateTime.now(),
            eventType = "rating",
            itemId    = req.itemId,
            payload   = mapOf("rating" to req.rating, "rec_id" to req.recId),
        ))

        // rec_items 평점 업데이트
        val recId = runCatching { UUID.fromString(req.recId) }.getOrNull()
        if (recId != null) {
            recItemRepo.findByRecId(recId)
                .firstOrNull { it.itemId == req.itemId }
                ?.let { it.rated = req.rating; recItemRepo.save(it) }

            val rec = recRepo.findById(recId).orElse(null)
            rec?.let { it.chosenItemId = req.itemId; recRepo.save(it) }
        }

        return mapOf("ok" to true)
    }

    /** 아이템 완료 + 완료 후 감정 변화 */
    @PostMapping("/complete")
    fun complete(@RequestBody req: CompleteReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()

        // events 로그
        eventRepo.save(Event(
            eventId   = UUID.randomUUID(),
            userId    = userId,
            timestamp = OffsetDateTime.now(),
            eventType = "completion",
            itemId    = req.itemId,
            payload   = mapOf("mood_after" to (req.moodAfter ?: emptyMap<String, Double>())),
        ))

        // rec_items 완료 표시 (가장 최근 미완료 행)
        recItemRepo.findByItemIdAndRatedIsNotNull(req.itemId)
            .filter { !it.completed }
            .maxByOrNull { it.createdAt }
            ?.let { it.completed = true; it.completedAt = OffsetDateTime.now(); recItemRepo.save(it) }

        return mapOf("ok" to true)
    }
}
