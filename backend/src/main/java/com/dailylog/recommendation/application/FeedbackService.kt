package com.dailylog.recommendation.application

import com.dailylog.recommendation.domain.model.DailyInsight
import com.dailylog.recommendation.domain.model.Recommendation
import com.dailylog.recommendation.domain.repository.ActivityCatalogRepository
import com.dailylog.recommendation.domain.repository.BanditStatRepository
import com.dailylog.recommendation.domain.repository.DailyInsightRepository
import com.dailylog.recommendation.domain.repository.RecommendationRepository
import com.dailylog.infrastructure.ai.AiInsightReq
import com.dailylog.infrastructure.ai.AiServerClient
import com.dailylog.infrastructure.observability.ApiMetrics
import com.dailylog.infrastructure.ratelimit.RateLimitKey
import com.dailylog.infrastructure.ratelimit.RateLimitService
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.Duration
import java.util.UUID
import kotlin.math.ln
import kotlin.random.Random

@Service
class FeedbackService(
    private val insightRepo: DailyInsightRepository,
    private val activityRepo: ActivityCatalogRepository,
    private val banditRepo: BanditStatRepository,
    private val recRepo: RecommendationRepository,
    private val aiClient: AiServerClient,
    private val rateLimitService: RateLimitService,
    private val metrics: ApiMetrics,
    private val redis: StringRedisTemplate,
) {
    private val mapper = jacksonObjectMapper()
    private val cacheTtl = Duration.ofHours(1)

    fun feedbackToday(userId: UUID, dateLocal: String?): Map<String, Any> {
        val cacheKey = "feedback:${userId}:${dateLocal ?: "latest"}"
        val cached = redis.opsForValue().get(cacheKey)
        if (cached != null) {
            @Suppress("UNCHECKED_CAST")
            return mapper.readValue(cached, Map::class.java) as Map<String, Any>
        }

        val rateLimit = rateLimitService.check(userId, RateLimitKey.FEEDBACK)
        if (!rateLimit.allowed) {
            throw ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "feedback rate exceeded")
        }

        val insight = insightRepo.findTopByUserIdOrderByInsightIdDesc(userId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "today insight not found")

        val selectedAxis = insight.selectedAxis
        val wellnessScores = insight.wellnessScores
        val ekmanEmotions = insight.ekmanEmotions

        val existingRecs = recRepo.findBySessionId(insight.sessionId)
        if (existingRecs.isNotEmpty()) {
            val recItems = buildRecItems(existingRecs)
            val insightText = buildInsightText(selectedAxis, wellnessScores)
            val result = buildResult(insight, insightText, recItems, existingRecs.first().sessionId.toString())
            redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), cacheTtl)
            return result
        }

        val activities = activityRepo.findByTargetAxis(selectedAxis)
        val statMap = banditRepo.findBySelectedAxis(selectedAxis).associateBy { it.activityId }
        val scored = activities.map { activity ->
            val stat = statMap[activity.activityId]
            val alpha = (stat?.successCount ?: 1) + 1.0
            val beta = (stat?.failureCount ?: 1) + 1.0
            activity to sampleBeta(alpha, beta)
        }.sortedByDescending { it.second }

        val top3 = scored.take(3)
        val savedRecs = top3.map { (activity, _) ->
            recRepo.save(Recommendation(userId = userId, sessionId = insight.sessionId, activityId = activity.activityId))
        }

        val recItems = top3.mapIndexed { index, (activity, score) ->
            mapOf(
                "item_id" to activity.activityId.toString(),
                "activity_id" to activity.activityId,
                "title" to activity.title,
                "desc" to (activity.description ?: ""),
                "target_axis" to activity.targetAxis,
                "score" to score,
                "rank" to (index + 1),
                "reason_code" to "bandit_thompson",
                "strategy_hint" to selectedAxis,
                "category" to activity.targetAxis,
                "duration" to 15,
                "place" to "any",
                "social" to "solo",
                "mood_target" to activity.targetAxis,
            )
        }

        val insightText = try {
            aiClient.getInsight(AiInsightReq(userId.toString(), wellnessScores, ekmanEmotions, selectedAxis)).insightText
        } catch (_: Exception) {
            buildInsightText(selectedAxis, wellnessScores)
        }

        metrics.recordRecommendation(userId.toString(), "bandit-v1", recItems.size, false)

        val result = buildResult(insight, insightText, recItems, savedRecs.first().recId.toString())
        redis.opsForValue().set(cacheKey, mapper.writeValueAsString(result), cacheTtl)
        return result
    }

    fun rate(userId: UUID, recId: String, rating: Int): Map<String, Boolean> {
        if (rating !in 1..5) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rating must be 1-5")
        }

        val recIdLong = recId.toLongOrNull() ?: return mapOf("ok" to false)
        val rec = recRepo.findById(recIdLong).orElse(null) ?: return mapOf("ok" to true)
        if (rec.userId != userId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }

        rec.feedbackScore = rating
        recRepo.save(rec)

        val activity = activityRepo.findById(rec.activityId).orElse(null)
        if (activity != null) {
            val stat = banditRepo.findBySelectedAxisAndActivityId(activity.targetAxis, rec.activityId)
            if (stat != null) {
                if (rating >= 4) {
                    stat.successCount++
                } else if (rating <= 2) {
                    stat.failureCount++
                }
                banditRepo.save(stat)
            }
        }

        redis.delete("feedback:${userId}:latest")
        return mapOf("ok" to true)
    }

    fun complete(userId: UUID, itemId: String): Map<String, Boolean> {
        val activityId = itemId.toIntOrNull()
        if (activityId != null) {
            val latestInsight = insightRepo.findTopByUserIdOrderByInsightIdDesc(userId)
            if (latestInsight != null) {
                val recs = recRepo.findBySessionId(latestInsight.sessionId)
                val rec = recs.firstOrNull { it.activityId == activityId && it.isSuccess != true }
                if (rec != null) {
                    rec.isSuccess = true
                    recRepo.save(rec)
                    val activity = activityRepo.findById(activityId).orElse(null)
                    if (activity != null) {
                        val stat = banditRepo.findBySelectedAxisAndActivityId(activity.targetAxis, activityId)
                        if (stat != null) {
                            stat.successCount++
                            banditRepo.save(stat)
                        }
                    }
                }
            }
        }
        return mapOf("ok" to true)
    }

    private fun buildRecItems(recs: List<Recommendation>): List<Map<String, Any>> =
        recs.mapIndexed { index, rec ->
            val activity = activityRepo.findById(rec.activityId).orElse(null)
            mapOf(
                "item_id" to rec.activityId.toString(),
                "activity_id" to rec.activityId,
                "title" to (activity?.title ?: ""),
                "desc" to (activity?.description ?: ""),
                "target_axis" to (activity?.targetAxis ?: ""),
                "score" to 0.0,
                "rank" to (index + 1),
                "reason_code" to "cached",
                "strategy_hint" to (activity?.targetAxis ?: ""),
                "category" to (activity?.targetAxis ?: ""),
                "duration" to 15,
                "place" to "any",
                "social" to "solo",
                "mood_target" to (activity?.targetAxis ?: ""),
            )
        }

    private fun buildInsightText(axis: String, wellness: Map<String, Double>): String {
        val score = wellness[axis] ?: 0.5
        return when {
            score < 0.35 -> "Today $axis needs more support. Try a small recovery action."
            score > 0.7 -> "Today $axis looks strong. Keep the flow going."
            else -> "Today $axis looks balanced. A small adjustment may still help."
        }
    }

    private fun buildResult(
        insight: DailyInsight,
        insightText: String,
        recItems: List<Map<String, Any>>,
        recId: String,
    ): Map<String, Any> {
        val wellness = insight.wellnessScores
        return mapOf(
            "insight" to mapOf(
                "metric" to insight.selectedAxis,
                "percentile" to 50,
                "sample_n" to 0,
                "statement" to insightText,
                "wellness_pct" to wellness.mapValues { (_, value) -> (value * 100).toInt() },
            ),
            "recommendations" to recItems,
            "rec_id" to recId,
            "exploration" to mapOf("explored" to false),
            "model_version" to "bandit-v1",
            "wellness_metrics" to wellness,
        )
    }

    private fun sampleBeta(alpha: Double, beta: Double): Double {
        val x = sampleGamma(alpha)
        val y = sampleGamma(beta)
        return x / (x + y)
    }

    private fun sampleGamma(shape: Double): Double {
        if (shape < 1.0) {
            return sampleGamma(shape + 1.0) * Math.pow(Random.nextDouble(), 1.0 / shape)
        }
        val d = shape - 1.0 / 3.0
        val c = 1.0 / Math.sqrt(9.0 * d)
        while (true) {
            var x: Double
            var v: Double
            do {
                x = Random.nextGaussian()
                v = 1.0 + c * x
            } while (v <= 0)
            v *= v * v
            val u = Random.nextDouble()
            if (u < 1.0 - 0.0331 * (x * x) * (x * x)) {
                return d * v
            }
            if (ln(u) < 0.5 * x * x + d * (1.0 - v + ln(v))) {
                return d * v
            }
        }
    }
}

private fun Random.nextGaussian(): Double {
    var u1: Double
    do {
        u1 = nextDouble()
    } while (u1 == 0.0)
    val u2 = nextDouble()
    return Math.sqrt(-2.0 * ln(u1)) * Math.cos(2.0 * Math.PI * u2)
}

