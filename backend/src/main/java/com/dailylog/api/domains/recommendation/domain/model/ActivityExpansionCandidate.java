package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class ActivityExpansionCandidate {
    private Integer candidateId;
    private String selectedAxis;
    private String sourceText;
    private String normalizedAction;
    private String sourceType;
    private Integer seenCount;
    private Integer positiveCount;
    private Integer promotedActivityId;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
