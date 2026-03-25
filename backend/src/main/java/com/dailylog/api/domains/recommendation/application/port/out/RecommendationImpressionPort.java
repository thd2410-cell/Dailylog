package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.RecommendationImpression;

import java.util.List;

public interface RecommendationImpressionPort {
    void saveAll(List<RecommendationImpression> impressions);
}
