package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DailyInsightPort {
    Optional<DailyInsight> findBySessionId(UUID sessionId);
    Optional<DailyInsight> findLatestByUserId(UUID userId);
    List<DailyInsight> findByUserIdWithDateRange(UUID userId, java.time.LocalDate from, java.time.LocalDate to);
    void save(DailyInsight insight);
}
