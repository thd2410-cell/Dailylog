package com.dailylog.api.global.external.ai.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

public class AiResponse {

    @Getter @Setter
    public static class CheckinNext {
        private String question;
        private String slot;
        private String type;
        private String inputType;
        private List<String> choices;
        private Map<String, Integer> scale;
        private String reason;
        private String modelVersion;
    }

    @Getter @Setter
    public static class DiaryGenerate {
        private String title;
        private String body;
        private List<String> tags;
        private List<String> highlights;
        private List<String> challenges;
        private Map<String, Double> ekmanEmotions;
        private Map<String, Double> wellnessScores;
        private String selectedAxis;
        private TomorrowAction tomorrowAction;
    }

    @Getter @Setter
    public static class TomorrowAction {
        private String content;
        private String scheduledAt;
        private boolean hasSchedule;
    }

    @Getter @Setter
    public static class Insight {
        private String text;
    }

    @Getter @Setter
    public static class Embed {
        private List<Double> embedding;
    }
}
