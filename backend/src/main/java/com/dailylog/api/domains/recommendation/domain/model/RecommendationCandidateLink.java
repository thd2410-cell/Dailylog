package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class RecommendationCandidateLink {
    private Integer recommendationId;
    private Integer candidateId;
    private Integer activityId;
    private OffsetDateTime createdAt;
}
