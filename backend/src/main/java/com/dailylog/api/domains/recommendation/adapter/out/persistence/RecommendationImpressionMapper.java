package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.RecommendationImpressionPort;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationImpression;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RecommendationImpressionMapper extends RecommendationImpressionPort {
    @Override
    void saveAll(List<RecommendationImpression> impressions);
}
