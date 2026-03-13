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

// ?€?€ AI Server ?”ì²­/?‘ë‹µ DTOs ?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€

data class AiCheckinNextReq(
    val userKey: String,
    val sessionId: String,
    val dateLocal: String,
    val state: Map<String, Any>,
    val conversationHistory: List<Map<String, String>> = emptyList(),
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

data class AiDiaryGenerateRes(
    val title: String,
    val content: String,
    val highlights: List<String> = emptyList(),
    val challenges: List<String> = emptyList(),
    val tomorrowAction: Map<String, Any> = emptyMap(),
    val tags: List<String> = emptyList(),
    val moodVector: Map<String, Double> = emptyMap(),
    val dominantEmotion: String = "neutral",
    val ekmanEmotions: Map<String, Double> = emptyMap(),
    val wellnessMetrics: Map<String, Double> = emptyMap(),
    val modelVersion: String = "diary-v2",
)

data class AiInsightReq(
    val userKey: String,
    val wellnessScores: Map<String, Double>,
    val ekmanEmotions: Map<String, Double>,
    val selectedAxis: String,
)

data class AiInsightRes(
    val insightText: String,
    val modelVersion: String = "insight-v1",
)

data class AiEmbedReq(val entryId: String, val content: String, val tags: List<String>)
data class AiEmbedRes(val entryId: String, val vector: List<Double>?, val dim: Int?, val error: String?)

// ?€?€ WebClient ?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€?€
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

    fun getInsight(req: AiInsightReq): AiInsightRes {
        val start = System.currentTimeMillis()
        return try {
            val res = client.post().uri("/ai/insight/text")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono<AiInsightRes>()
                .timeout(Duration.ofSeconds(20))
                .block()!!
            metrics.recordAiCall("insight_text", res.modelVersion, System.currentTimeMillis() - start, true)
            res
        } catch (e: Exception) {
            metrics.recordAiCall("insight_text", "fallback", System.currentTimeMillis() - start, false)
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

