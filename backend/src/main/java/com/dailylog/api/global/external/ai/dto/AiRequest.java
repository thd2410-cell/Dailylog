package com.dailylog.api.global.external.ai.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

public class AiRequest {

    @Getter @Builder
    public static class CheckinNext {
        private String userKey;
        private String sessionId;
        private String dateLocal;
        private int turnCount;
        private int turnLimit;
        private Map<String, String> alreadyExtracted;
        private List<Map<String, String>> conversationHistory;
        // 하위 호환
        private List<Map<String, String>> messages;
        private String currentSlot;
    }

    @Getter @Builder
    public static class DiaryGenerate {
        private String userKey;
        private String sessionId;
        private Map<String, Object> slots;
        private Map<String, String> stylePrefs;
    }

    @Getter @Builder
    public static class Insight {
        private String userKey;
        private String selectedAxis;
        private Map<String, Double> wellnessScores;
        private Map<String, Double> ekmanEmotions;
    }

    @Getter @Builder
    public static class RecommendationMessage {
        private String userKey;
        private Map<String, Double> wellnessScores;
        private Map<String, Double> ekmanEmotions;
        private String selectedAxis;
        private String activityTitle;
        private String activityDescription;
    }

    @Getter @Builder
    public static class Embed {
        private String entryId;
        private String content;
        private List<String> tags;
    }
}
