package com.dailylog.api.global.external.ai.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

public class AiRequest {

    @Getter @Builder
    public static class CheckinNext {
        private List<Map<String, String>> messages;
        private String currentSlot;
    }

    @Getter @Builder
    public static class DiaryGenerate {
        private Map<String, Object> slots;
    }

    @Getter @Builder
    public static class Insight {
        private String userId;
        private String selectedAxis;
        private Map<String, Double> wellnessScores;
    }

    @Getter @Builder
    public static class Embed {
        private String userId;
        private Integer diaryId;
        private String text;
    }
}
