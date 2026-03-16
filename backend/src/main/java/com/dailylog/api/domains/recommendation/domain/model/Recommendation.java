package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class Recommendation {
    private Long recId;
    private UUID userId;
    private UUID sessionId;
    private Long activityId;
    private Integer feedbackScore;
    private Boolean isSuccess;
}
