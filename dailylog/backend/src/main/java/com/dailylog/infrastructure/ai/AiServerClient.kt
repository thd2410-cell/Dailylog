package com.dailylog.infrastructure.ai

import com.dailylog.infrastructure.observability.ApiMetrics
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.codec.json.Jackson2JsonDecoder
import org.springframework.http.codec.json.Jackson2JsonEncoder
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.util.retry.Retry
import java.time.Duration

// ── AI Server 요청/응답 DTOs ──────────────────────────────────────────────────

data class AiCheckinNextReq(
    val userKey: String,
    val sessionId: String,
    val dateLocal: String,
    val state: Map<String, Any>,
    val ragSnippets: List<String> = emptyList(),
)

data class AiCheckinNextRes(
    val type: String,
    val slot: String?,
    val question: String?,
    val inputType: String?,
    val choices: List<String>?,
    val scale: Map<String, Int>?,
    val reason: String?,
    val modelVersion: String?,
)

data class AiDiaryGenerateReq(
    val userKey: String,
    val sessionId: String,
    val slots: Map<String, Any>,
    val ragSnippets: List<String> = emptyList(),
    val stylePrefs: Map<String, String> = mapOf("tone" to "warm", "length" to "medium"),
)

data class TomorrowActionRes(
    val text: String = "",
    val timeBudget: Int = 15,
    val hasSchedule: Boolean = false,
)

data class AiDiaryGenerateRes(
    val title: String,
    val content: String,
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val tags: List<String> = emptyList(),
    // 하위 호환 3축
    val moodVector: Map<String, Double> = emptyMap(),
    // 7 Ekman 감정
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    // 6축 웰니스
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val modelVersion: String = "diary-v2",
)

data class AiFeedbackReq(
    val userKey: String,
    val dateLocal: String,
    val moodVector: Map<String, Double>,
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val ageGroup: String,
    val constraints: Map<String, Any>,
    val recentRecs: List<Map<String, Any>>,
    val segmentStats: Map<String, Any>,
    val segmentMoodPopulation: Map<String, List<Double>>,
)

data class AiFeedbackRes(
    val insight: Map<String, Any>,
    val recommendations: List<Map<String, Any>>,
    val exploration: Map<String, Any>,
    val modelVersion: String,
)

data class AiEmbedReq(val entryId: String, val content: String, val tags: List<String>)
data class AiEmbedRes(val entryId: String, val vector: List<Double>?, val dim: Int?, val error: String?)

// ── WebClient ─────────────────────────────────────────────────────────────────
@Component
class AiServerClient(
    @Value("\${ai-server.url}") private val aiUrl: String,
    @Value("\${ai-server.timeout-seconds:60}") private val timeoutSec: Long,
    private val metrics: ApiMetrics,
) {
    private val mapper = jacksonObjectMapper()
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    private val client = WebClient.builder()
        .baseUrl(aiUrl)
        .codecs { config ->
            config.defaultCodecs().maxInMemorySize(2 * 1024 * 1024)
            config.defaultCodecs().jackson2JsonEncoder(Jackson2JsonEncoder(mapper))
            config.defaultCodecs().jackson2JsonDecoder(Jackson2JsonDecoder(mapper))
        }
        .build()

    fun checkinNext(req: AiCheckinNextReq): AiCheckinNextRes {
        val start = System.currentTimeMillis()
        return try {
            val res = client.post().uri("/ai/checkin/next")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono<AiCheckinNextRes>()
                .timeout(Duration.ofSeconds(20))
                .retryWhen(Retry.backoff(2, Duration.ofMillis(500)))
                .block()!!
            metrics.recordAiCall("checkin_next", res.modelVersion ?: "unknown", System.currentTimeMillis() - start, true)
            res
        } catch (e: Exception) {
            metrics.recordAiCall("checkin_next", "fallback", System.currentTimeMillis() - start, false)
            throw e
        }
    }

    fun diaryGenerate(req: AiDiaryGenerateReq): AiDiaryGenerateRes {
        val start = System.currentTimeMillis()
        return try {
            val res = client.post().uri("/ai/diary/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono<AiDiaryGenerateRes>()
                .timeout(Duration.ofSeconds(timeoutSec))
                .retryWhen(Retry.backoff(1, Duration.ofSeconds(2)))
                .block()!!
            metrics.recordAiCall("diary_generate", res.modelVersion, System.currentTimeMillis() - start, true)
            res
        } catch (e: Exception) {
            metrics.recordAiCall("diary_generate", "fallback", System.currentTimeMillis() - start, false)
            throw e
        }
    }

    fun feedbackToday(req: AiFeedbackReq): AiFeedbackRes {
        val start = System.currentTimeMillis()
        return try {
            val res = client.post().uri("/ai/feedback/today")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono<AiFeedbackRes>()
                .timeout(Duration.ofSeconds(30))
                .block()!!
            metrics.recordAiCall("feedback_today", res.modelVersion, System.currentTimeMillis() - start, true)
            res
        } catch (e: Exception) {
            metrics.recordAiCall("feedback_today", "fallback", System.currentTimeMillis() - start, false)
            throw e
        }
    }

    fun embedEntry(req: AiEmbedReq): AiEmbedRes? = try {
        client.post().uri("/ai/embed/entry")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(req)
            .retrieve()
            .bodyToMono<AiEmbedRes>()
            .timeout(Duration.ofSeconds(10))
            .block()
    } catch (e: Exception) { null }
}
