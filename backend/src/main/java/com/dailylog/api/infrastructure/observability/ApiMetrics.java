package com.dailylog.api.infrastructure.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class ApiMetrics {

    private final MeterRegistry registry;

    public ApiMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordAiCall(String endpoint, boolean success, long durationMs) {
        Counter.builder("ai_call_total")
                .tag("endpoint", endpoint)
                .tag("success", String.valueOf(success))
                .register(registry)
                .increment();

        Timer.builder("ai_call_latency_ms")
                .tag("endpoint", endpoint)
                .register(registry)
                .record(Duration.ofMillis(durationMs));
    }

    public void recordRecommendationServed() {
        Counter.builder("recommendation_served_total")
                .register(registry)
                .increment();
    }

    public void recordRateLimitHit(String key) {
        Counter.builder("rate_limit_hit_total")
                .tag("key", key)
                .register(registry)
                .increment();
    }
}
