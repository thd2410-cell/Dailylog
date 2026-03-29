package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class Recommendation {
    private Integer recId;
    private UUID userId;
    private UUID sessionId;
    private String selectedAxis;
    private String sourceType;
    private String candidateIdsJson;
    private Integer activityId;
    private String reasonText;
    private String recommendationMessage;
    private Integer feedbackScore;
    private Boolean isSuccess;
    private Double effectScore;
    private OffsetDateTime createdAt;
}
