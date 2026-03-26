package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.Recommendation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecommendationPort {
    List<Recommendation> findByUserIdAndSessionId(UUID userId, UUID sessionId);
    Optional<Recommendation> findByUserIdAndSessionDate(UUID userId, LocalDate sessionDate);
    Optional<Recommendation> findById(Integer recId);
    Optional<Recommendation> findLatestUnratedByUserId(UUID userId);
    int countRatedByUserId(UUID userId);
    List<Integer> findTopActivityIdsByUserAndAxis(UUID userId, String selectedAxis, int limit);
    List<Integer> findTopActivityIdsByAxis(String selectedAxis, int limit);
    List<Integer> findTopActivityIdsBySegmentAndAxis(
            UUID excludeUserId,
            String selectedAxis,
            String gender,
            java.time.LocalDate birthDateFrom,
            java.time.LocalDate birthDateTo,
            String job,
            int limit
    );
    List<Recommendation> findRatedByAxis(String selectedAxis);
    List<Recommendation> findYesterdayUnrated(UUID userId, LocalDate yesterday);
    List<Recommendation> findRecentRatedByUserId(UUID userId, int limit);
    void save(Recommendation recommendation);
    void update(Recommendation recommendation);
}
