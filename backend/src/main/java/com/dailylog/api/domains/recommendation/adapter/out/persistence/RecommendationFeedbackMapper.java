package com.dailylog.api.domains.recommendation.adapter.out.persistence;

import com.dailylog.api.domains.recommendation.application.port.out.RecommendationFeedbackPort;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationFeedback;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecommendationFeedbackMapper extends RecommendationFeedbackPort {
    @Override
    void save(RecommendationFeedback feedback);
}
