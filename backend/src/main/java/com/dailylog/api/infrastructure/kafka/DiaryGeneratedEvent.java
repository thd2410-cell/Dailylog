package com.dailylog.api.infrastructure.kafka;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class DiaryGeneratedEvent {
    private UUID userId;
    private UUID sessionId;
    private String selectedAxis;
    private List<String> actionTags;
    private Double happinessScore;
    private String dominantEmotion;
    private String tomorrowActionContent;
}
