package com.dailylog.api.controller

import com.dailylog.domain.model.Recommendation
import com.dailylog.domain.repository.*
import com.dailylog.infrastructure.ai.AiInsightReq
import com.dailylog.infrastructure.ai.AiServerClient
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
import kotlin.math.ln
import kotlin.random.Random

data class RateReq(val recId: String, val itemId: String, val rating: Int)
data class CompleteReq(val itemId: String, val moodAfter: Map<String, Double>? = null)

@RestController
@RequestMapping("/feedback")
class FeedbackController(
    private val insightRepo: DailyInsightRepository,
    private val activityRepo: ActivityCatalogRepository,
    private val banditRepo: BanditStatRepository,
    private val recRepo: RecommendationRepository,
    private val sessionRepo: ConversationSessionRepository,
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

        val cacheKey = "feedback:${userId}:${dateLocal ?: "latest"}"
        val cached   = redis.opsForValue().get(cacheKey)
        if (cached != null) {
            @Suppress("UNCHECKED_CAST")
            return mapper.readValue(cached, Map::class.java) as Map<String, Any>
        }

        val rl = rateLimitService.check(userId, RateLimitKey.FEEDBACK)
        if (!rl.allowed) throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "피드백 한도 초과")

        // 최신 daily_insight 조회
        val insight = insightRepo.findTopByUserIdOrderByInsightIdDesc(userId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "오늘 작성된 일기가 없습니다. 먼저 체크인을 완료해주세요.")

        val selectedAxis = insight.selectedAxis
        val wellnessScores = insight.wellnessScores
        val ekmanEmotions  = insight.ekmanEmotions

        // 이미 이 세션에 추천이 있으면 그대로 반환
        val existingRecs = recRepo.findBySessionId(insight.sessionId)
        if (existingRecs.isNotEmpty()) {
            val recItems = buildRecItems(existingRecs)
            val insightText = buildInsightText(selectedAxis, wellnessScores)
            val result = buildResult(insight, insightText, recItems, existingRecs.first().sessionId.toString())
            redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), CACHE_TTL)
            return result
        }

        // Thompson Sampling으로 추천 계산
        val activities  = activityRepo.findByTargetAxis(selectedAxis)
        val banditStats = banditRepo.findBySelectedAxis(selectedAxis)
        val statMap     = banditStats.associateBy { it.activityId }

        val scored = activities.map { act ->
            val stat = statMap[act.activityId]
            val alpha = (stat?.successCount ?: 1) + 1.0
            val beta  = (stat?.failureCount  ?: 1) + 1.0
            // Beta 분포에서 샘플링 (Johnk 방법 간소화: Gamma 비율)
            val sample = sampleBeta(alpha, beta)
            act to sample
        }.sortedByDescending { it.second }

        // 상위 3개 추천 저장
        val top3 = scored.take(3)
        val savedRecs = top3.map { (act, score) ->
            recRepo.save(Recommendation(
                userId      = userId,
                sessionId   = insight.sessionId,
                activityId  = act.activityId,
            ))
        }

        val recItems = top3.mapIndexed { i, (act, score) ->
            mapOf(
                "item_id"        to act.activityId.toString(),
                "activity_id"    to act.activityId,
                "title"          to act.title,
                "desc"           to (act.description ?: ""),
                "target_axis"    to act.targetAxis,
                "score"          to score,
                "rank"           to (i + 1),
                "reason_code"    to "bandit_thompson",
                "strategy_hint"  to selectedAxis,
                // 하위 호환
                "category"       to act.targetAxis,
                "duration"       to 15,
                "place"          to "any",
                "social"         to "solo",
                "mood_target"    to act.targetAxis,
            )
        }

        // AI 인사이트 텍스트 생성 (실패 시 폴백)
        val insightText = try {
            aiClient.getInsight(AiInsightReq(userId.toString(), wellnessScores, ekmanEmotions, selectedAxis)).insightText
        } catch (e: Exception) {
            buildInsightText(selectedAxis, wellnessScores)
        }

        metrics.recordRecommendation(userId.toString(), "bandit-v1", recItems.size, false)

        val result = buildResult(insight, insightText, recItems, savedRecs.first().recId.toString())
        redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), CACHE_TTL)
        return result
    }

    @PostMapping("/rate")
    fun rate(@RequestBody req: RateReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        if (req.rating !in 1..5) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rating must be 1-5")

        val recId = req.recId.toLongOrNull() ?: return mapOf("ok" to false)
        val rec   = recRepo.findById(recId).orElse(null) ?: return mapOf("ok" to true)
        if (rec.userId != userId) throw ResponseStatusException(HttpStatus.FORBIDDEN)

        rec.feedbackScore = req.rating
        recRepo.save(rec)

        // bandit_stats 업데이트
        val activity = activityRepo.findById(rec.activityId).orElse(null)
        if (activity != null) {
            val stat = banditRepo.findBySelectedAxisAndActivityId(activity.targetAxis, rec.activityId)
            if (stat != null) {
                if (req.rating >= 4) stat.successCount++ else if (req.rating <= 2) stat.failureCount++
                banditRepo.save(stat)
            }
        }

        // 캐시 무효화
        redis.delete("feedback:${userId}:latest")
        return mapOf("ok" to true)
    }

    @PostMapping("/complete")
    fun complete(@RequestBody req: CompleteReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()

        // 최근 미완료 추천에서 해당 activity 찾기
        val activityId = req.itemId.toIntOrNull()
        if (activityId != null) {
            val latest = insightRepo.findTopByUserIdOrderByInsightIdDesc(userId)
            if (latest != null) {
                val recs = recRepo.findBySessionId(latest.sessionId)
                val rec  = recs.firstOrNull { it.activityId == activityId && it.isSuccess != true }
                if (rec != null) {
                    rec.isSuccess = true
                    recRepo.save(rec)
                    // bandit success++
                    val activity = activityRepo.findById(activityId).orElse(null)
                    if (activity != null) {
                        val stat = banditRepo.findBySelectedAxisAndActivityId(activity.targetAxis, activityId)
                        if (stat != null) { stat.successCount++; banditRepo.save(stat) }
                    }
                }
            }
        }
        return mapOf("ok" to true)
    }

    // ── 헬퍼 ──────────────────────────────────────────────────────────────────

    private fun buildRecItems(recs: List<Recommendation>): List<Map<String, Any>> =
        recs.mapIndexed { i, rec ->
            val act = activityRepo.findById(rec.activityId).orElse(null)
            mapOf(
                "item_id"       to rec.activityId.toString(),
                "activity_id"   to rec.activityId,
                "title"         to (act?.title ?: ""),
                "desc"          to (act?.description ?: ""),
                "target_axis"   to (act?.targetAxis ?: ""),
                "score"         to 0.0,
                "rank"          to (i + 1),
                "reason_code"   to "cached",
                "strategy_hint" to (act?.targetAxis ?: ""),
                "category"      to (act?.targetAxis ?: ""),
                "duration"      to 15,
                "place"         to "any",
                "social"        to "solo",
                "mood_target"   to (act?.targetAxis ?: ""),
            )
        }

    private val AXIS_KO = mapOf(
        "stability"   to "안정감",
        "achievement" to "성취감",
        "energy"      to "활력",
        "connection"  to "유대감",
        "joy"         to "즐거움",
        "ease"        to "여유",
    )

    private fun buildInsightText(axis: String, wellness: Map<String, Double>): String {
        val axisKo = AXIS_KO[axis] ?: axis
        val score  = wellness[axis] ?: 0.5
        return when {
            score < 0.35 -> "오늘은 ${axisKo}이 조금 낮은 편이에요. 나를 위한 작은 회복 활동이 도움이 될 수 있어요."
            score > 0.7  -> "오늘 ${axisKo}이 좋은 상태예요. 이 에너지를 잘 이어가 보세요."
            else         -> "오늘 ${axisKo}은 평소와 비슷한 수준이에요. 꾸준한 기록이 패턴을 보여줄 거예요."
        }
    }

    private fun buildResult(
        insight: com.dailylog.domain.model.DailyInsight,
        insightText: String,
        recItems: List<Map<String, Any>>,
        recId: String,
    ): Map<String, Any> {
        val wellness = insight.wellnessScores
        return mapOf(
            "insight" to mapOf(
                "metric"       to insight.selectedAxis,
                "percentile"   to 50,
                "sample_n"     to 0,
                "statement"    to insightText,
                "wellness_pct" to wellness.mapValues { (_, v) -> (v * 100).toInt() },
            ),
            "recommendations" to recItems,
            "rec_id"          to recId,
            "exploration"     to mapOf("explored" to false),
            "model_version"   to "bandit-v1",
            "wellness_metrics" to wellness,
        )
    }

    /** Beta(alpha, beta) 샘플링 — Gamma 비율 방법 */
    private fun sampleBeta(alpha: Double, beta: Double): Double {
        val x = sampleGamma(alpha)
        val y = sampleGamma(beta)
        return x / (x + y)
    }

    private fun sampleGamma(shape: Double): Double {
        // Marsaglia-Tsang method (shape >= 1)
        if (shape < 1.0) return sampleGamma(shape + 1.0) * Math.pow(Random.nextDouble(), 1.0 / shape)
        val d = shape - 1.0 / 3.0
        val c = 1.0 / Math.sqrt(9.0 * d)
        while (true) {
            var x: Double
            var v: Double
            do { x = Random.nextGaussian(); v = 1.0 + c * x } while (v <= 0)
            v = v * v * v
            val u = Random.nextDouble()
            if (u < 1.0 - 0.0331 * (x * x) * (x * x)) return d * v
            if (ln(u) < 0.5 * x * x + d * (1.0 - v + ln(v))) return d * v
        }
    }
}

private fun Random.nextGaussian(): Double {
    var u1: Double; var u2: Double
    do { u1 = nextDouble() } while (u1 == 0.0)
    u2 = nextDouble()
    return Math.sqrt(-2.0 * ln(u1)) * Math.cos(2.0 * Math.PI * u2)
}
