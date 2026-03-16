package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class Recommendation {
    private Integer recId;
    private UUID userId;
    private Integer sessionId;
    private Integer activityId;
    private Integer feedbackScore;
    private Boolean isSuccess;
}
