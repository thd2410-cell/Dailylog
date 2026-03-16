package com.dailylog.infrastructure.ratelimit

import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.LocalDate
import java.util.UUID

enum class RateLimitKey(val configKey: String) {
    CHECKIN_QUESTION("checkin-per-day"),
    DIARY_GENERATE("diary-per-day"),
    FEEDBACK("feedback-per-day"),
}

data class RateLimitResult(val allowed: Boolean, val remaining: Int, val limit: Int)

@Service
class RateLimitService(
    private val redis: StringRedisTemplate,
    @Value("\${rate-limit.checkin-per-day:20}") private val checkinLimit: Int,
    @Value("\${rate-limit.diary-per-day:3}")    private val diaryLimit: Int,
    @Value("\${rate-limit.feedback-per-day:10}") private val feedbackLimit: Int,
) {
    fun check(userId: UUID, key: RateLimitKey): RateLimitResult {
        val limit = limitFor(key)
        val redisKey = "rl:${userId}:${key.name}:${LocalDate.now()}"

        val ops = redis.opsForValue()
        val current = ops.increment(redisKey) ?: 1L

        if (current == 1L) {
            // ?§Îäò ?êÏ†ïÍπåÏ? TTL ?§Ï†ï
            redis.expire(redisKey, Duration.ofDays(1))
        }

        val count = current.toInt()
        return RateLimitResult(
            allowed   = count <= limit,
            remaining = maxOf(0, limit - count),
            limit     = limit,
        )
    }

    private fun limitFor(key: RateLimitKey) = when (key) {
        RateLimitKey.CHECKIN_QUESTION -> checkinLimit
        RateLimitKey.DIARY_GENERATE   -> diaryLimit
        RateLimitKey.FEEDBACK         -> feedbackLimit
    }
}

