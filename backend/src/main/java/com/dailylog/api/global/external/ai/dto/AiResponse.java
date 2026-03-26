package com.dailylog.api.global.external.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

public class AiResponse {

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CheckinNext {
        private String message;   // AI 서버가 반환하는 필드
        private String question;  // 하위 호환
        private String slot;
        private String type;
        private String inputType;
        private List<String> choices;
        private Map<String, Integer> scale;
        private String reason;
        private String modelVersion;

        public String getEffectiveQuestion() {
            return message != null ? message : question;
        }
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DiaryGenerate {
        private String title;
        @JsonProperty("content")
        private String body;
        @JsonProperty("dominant_emotion")
        private String dominantEmotion;
        private List<String> tags;
        @JsonProperty("action_tags")
        private List<String> actionTags;
        private List<String> highlights;
        private List<String> challenges;
        @JsonProperty("ekman_emotions")
        private Map<String, Double> ekmanEmotions;
        @JsonProperty("wellness_metrics")
        private Map<String, Double> wellnessScores;
        @JsonProperty("selected_axis")
        private String selectedAxis;
        @JsonProperty("tomorrow_action")
        private TomorrowAction tomorrowAction;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TomorrowAction {
        @JsonProperty("content")
        private String content;
        @JsonProperty("hasSchedule")
        private boolean hasSchedule;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Insight {
        private String text;
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Embed {
        @JsonProperty("vector")
        private List<Double> embedding;
        @JsonProperty("model")
        private String modelVersion;
    }
}
