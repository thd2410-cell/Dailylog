package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

public class InsightResponse {

    @Getter @Builder
    public static class GraphData {
        private List<Entry> entries;
    }

    @Getter @Builder
    public static class Entry {
        private String date;
        private Map<String, Double> ekmanEmotions;
        private Map<String, Double> wellnessScores;
    }
}
