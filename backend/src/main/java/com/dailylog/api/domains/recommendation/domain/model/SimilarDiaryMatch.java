package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SimilarDiaryMatch {
    private Integer diaryId;
    private UUID userId;
    private UUID sessionId;
    private Double similarity;
}
