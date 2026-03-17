package com.dailylog.api.domains.recommendation.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class DailyInsight {
    private Integer insightId;
    private Integer sessionId;
    private UUID userId;
    private String ekmanEmotionsJson;
    private String wellnessScoresJson;
    private String sixStateScoresJson;
    private String selectedAxis;
    private LocalDate sessionDate;
}
