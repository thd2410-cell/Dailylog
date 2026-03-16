package com.dailylog.api.infrastructure.redis;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;

    public enum LimitKey {
        CHECKIN_QUESTION(20),
        DIARY_GENERATE(3),
        FEEDBACK(10);

        @Getter
        private final int limit;

        LimitKey(int limit) {
            this.limit = limit;
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static class RateLimitResult {
        private final boolean allowed;
        private final long remaining;
        private final int limit;
    }

    public RateLimitResult check(UUID userId, LimitKey key) {
        String redisKey = String.format("rl:%s:%s:%s", userId, key.name(), LocalDate.now());
        Long count = redisTemplate.opsForValue().increment(redisKey);
        if (count != null && count == 1) {
            redisTemplate.expire(redisKey, Duration.ofDays(1));
        }
        int limit = key.getLimit();
        long current = count != null ? count : 0;
        boolean allowed = current <= limit;
        long remaining = Math.max(0, limit - current);
        return new RateLimitResult(allowed, remaining, limit);
    }
}
