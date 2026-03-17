package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RecommendationFeedback {
    private Integer recommendationId;
    private Integer feedbackScore010;
    private Boolean rewardBinary;
    private LocalDateTime createdAt;
}
