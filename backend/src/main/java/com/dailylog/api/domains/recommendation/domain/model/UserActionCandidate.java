package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class UserActionCandidate {
    private Integer candidateId;
    private UUID userId;
    private String selectedAxis;
    private String sourceTag;
    private String normalizedAction;
    private Integer seenCount;
    private Integer positiveCount;
    private Integer recommendationCount;
    private Integer highScoreCount;
    private Double lastHappinessScore;
    private Integer promotedActivityId;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
