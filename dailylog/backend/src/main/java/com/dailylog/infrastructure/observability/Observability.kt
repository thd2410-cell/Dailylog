package com.dailylog.infrastructure.observability

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

@Component
class RequestIdFilter : OncePerRequestFilter() {

    override fun doFilterInternal(
        req: HttpServletRequest,
        res: HttpServletResponse,
        chain: FilterChain,
    ) {
        val requestId = req.getHeader("X-Request-ID") ?: UUID.randomUUID().toString()
        MDC.put("requestId", requestId)
        res.setHeader("X-Request-ID", requestId)
        try {
            chain.doFilter(req, res)
        } finally {
            MDC.clear()
        }
    }
}

@Component
class ApiMetrics(private val registry: MeterRegistry) {

    private val log = LoggerFactory.getLogger(ApiMetrics::class.java)

    fun recordAiCall(endpoint: String, modelVersion: String, latencyMs: Long, success: Boolean) {
        registry.counter(
            "ai_call_total",
            "endpoint", endpoint,
            "model_version", modelVersion,
            "success", success.toString(),
        ).increment()

        registry.timer("ai_call_latency_ms", "endpoint", endpoint)
            .record(java.time.Duration.ofMillis(latencyMs))

        log.info("ai_call endpoint={} model={} latency={}ms success={}", endpoint, modelVersion, latencyMs, success)
    }

    fun recordRecommendation(userId: String, modelVersion: String, itemCount: Int, explored: Boolean) {
        registry.counter(
            "recommendation_served_total",
            "model_version", modelVersion,
            "explored", explored.toString(),
        ).increment()
        log.info("recommendation user={} model={} items={} explored={}", userId, modelVersion, itemCount, explored)
    }

    fun recordRateLimit(userId: String, key: String) {
        registry.counter("rate_limit_hit_total", "key", key).increment()
        log.warn("rate_limit_hit user={} key={}", userId, key)
    }
}

