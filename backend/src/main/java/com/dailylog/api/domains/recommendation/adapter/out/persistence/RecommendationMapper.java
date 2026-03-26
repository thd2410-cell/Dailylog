package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface RecommendationMapper extends RecommendationPort {
    @Override
    List<Recommendation> findByUserIdAndSessionId(UUID userId, UUID sessionId);

    @Override
    Optional<Recommendation> findByUserIdAndSessionDate(UUID userId, LocalDate sessionDate);

    @Override
    Optional<Recommendation> findById(Integer recId);

    @Override
    Optional<Recommendation> findLatestUnratedByUserId(UUID userId);

    @Override
    int countRatedByUserId(UUID userId);

    @Override
    List<Integer> findTopActivityIdsByUserAndAxis(UUID userId, String selectedAxis, int limit);

    @Override
    List<Integer> findTopActivityIdsByAxis(String selectedAxis, int limit);

    @Override
    List<Integer> findTopActivityIdsBySegmentAndAxis(
            UUID excludeUserId,
            String selectedAxis,
            String gender,
            java.time.LocalDate birthDateFrom,
            java.time.LocalDate birthDateTo,
            String job,
            int limit
    );

    @Override
    List<Recommendation> findRatedByAxis(String selectedAxis);

    @Override
    List<Recommendation> findYesterdayUnrated(UUID userId, LocalDate yesterday);

    @Override
    List<Recommendation> findRecentRatedByUserId(UUID userId, int limit);

    @Override
    void save(Recommendation recommendation);

    @Override
    void update(Recommendation recommendation);
}
