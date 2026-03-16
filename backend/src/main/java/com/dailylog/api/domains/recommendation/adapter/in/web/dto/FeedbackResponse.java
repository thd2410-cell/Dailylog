package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class FeedbackResponse {

    @Getter @Builder
    public static class TodayRecommendations {
        private String selectedAxis;
        private String insightText;
        private List<RecommendationItem> recommendations;
    }

    @Getter @Builder
    public static class RecommendationItem {
        private Integer recId;
        private Integer activityId;
        private String title;
        private String description;
        private String targetAxis;
    }
}
