package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class RecommendationImpression {
    private Long impressionId;
    private UUID userId;
    private UUID sessionId;
    private Integer recId;
    private Integer activityId;
    private String selectedAxis;
    private String sourceType;
    private Integer rankOrder;
    private Double scoreTotal;
    private Double scoreAxis;
    private Double scorePreference;
    private Double scoreSimilarity;
    private Double scoreContext;
    private Double scoreBandit;
    private OffsetDateTime shownAt;
}
