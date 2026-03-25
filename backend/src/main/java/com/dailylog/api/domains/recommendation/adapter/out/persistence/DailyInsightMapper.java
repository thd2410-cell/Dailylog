package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface DailyInsightMapper extends DailyInsightPort {
    @Override
    Optional<DailyInsight> findBySessionId(UUID sessionId);

    @Override
    Optional<DailyInsight> findLatestByUserId(UUID userId);

    @Override
    List<DailyInsight> findByUserIdWithDateRange(java.util.UUID userId, java.time.LocalDate from, java.time.LocalDate to);

    @Override
    void save(DailyInsight insight);
}
