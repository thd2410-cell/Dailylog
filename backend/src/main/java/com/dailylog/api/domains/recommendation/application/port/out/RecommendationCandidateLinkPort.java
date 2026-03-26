package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.RecommendationCandidateLink;

import java.util.List;

public interface RecommendationCandidateLinkPort {
    void saveAll(List<RecommendationCandidateLink> links);
    List<RecommendationCandidateLink> findByRecommendationId(Integer recommendationId);
}
