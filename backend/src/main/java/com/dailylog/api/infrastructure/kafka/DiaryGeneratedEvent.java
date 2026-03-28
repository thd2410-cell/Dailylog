package com.dailylog.api.infrastructure.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiaryGeneratedEvent {
    private UUID userId;
    private UUID sessionId;
    private String selectedAxis;
    private List<String> actionTags;
    private Double happinessScore;
    private String dominantEmotion;
    private String tomorrowActionContent;
}
