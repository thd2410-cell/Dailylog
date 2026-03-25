package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class RecommendationFeedback {
    private Integer recommendationId;
    private Integer feedbackScore010;
    private Boolean rewardBinary;
    private OffsetDateTime createdAt;
}
