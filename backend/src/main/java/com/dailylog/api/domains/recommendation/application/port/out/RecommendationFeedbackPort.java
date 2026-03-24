package com.dailylog.api.domains.recommendation.application.port.out;

import com.dailylog.api.domains.recommendation.domain.model.RecommendationFeedback;

public interface RecommendationFeedbackPort {
    void save(RecommendationFeedback feedback);
}
