package com.dailylog.api.global.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisService {
    private final StringRedisTemplate redisTemplate;

    // 데이터를 저장 (Key, Value, 만료시간)
    public void save(String key, String value, long timeoutMs) {
        redisTemplate.opsForValue().set(key, value, Duration.ofMillis(timeoutMs));
    }

    // 데이터 조회
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // 데이터 삭제
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    // 키 존재 여부 확인 (Blacklist 체크 시 유용)
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
