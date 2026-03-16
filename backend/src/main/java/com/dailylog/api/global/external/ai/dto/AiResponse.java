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
    }

    @Getter @Setter
    public static class Embed {
        private List<Double> embedding;
    }
}
