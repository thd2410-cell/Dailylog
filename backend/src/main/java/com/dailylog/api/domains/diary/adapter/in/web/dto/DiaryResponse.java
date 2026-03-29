package com.dailylog.api.domains.diary.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DiaryResponse {

    @Getter @Builder
    public static class Detail {
        private Integer diaryId;
        private String entryId;
        private UUID sessionId;
        private String title;
        private String body;
        private String content;
        private List<String> tags;
        private Map<String, Double> moodVector;
        private String dominantEmotion;
        private Map<String, Double> ekmanEmotions;
        private Map<String, Double> wellnessMetrics;
        private String selectedAxis;
        private List<String> highlights;
        private List<String> challenges;
        private Map<String, Object> tomorrowAction;
        private boolean isArchived;
        private List<PhotoInfo> photos;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
        private RecommendationInfo activityRecommendation;
    }

    @Getter @Builder
    public static class RecommendationInfo {
        private Integer recId;
        private Integer activityId;
        private String title;
        private String description;
        private String selectedAxis;
        private String reasonText;
        private String recommendationMessage;
    }

    @Getter @Builder
    public static class PhotoInfo {
        private Integer photoId;
        private String imageUrl;
        private String url;
        private Integer displayOrder;
        private Integer sortOrder;
        private Integer positionX;
        private Integer positionY;
        private Integer width;
        private Integer height;
        private Long fileSize;
        private OffsetDateTime uploadedAt;
        private OffsetDateTime createdAt;
    }

    @Getter @Builder
    public static class MonthSummary {
        private List<DaySummary> days;
    }

    @Getter @Builder
    public static class DaySummary {
        private String date;
        private boolean hasDiary;
        private String entryId;
        private String title;
        private Map<String, Double> moodVector;
        private String dominantEmotion;
        private Map<String, Double> wellnessMetrics;
        private Map<String, Double> wellnessScores;
    }

    @Getter @Builder
    public static class DayDetail {
        private String date;
        private Detail diary;
        private List<Detail> diaries;
        private List<EventInfo> events;
        private List<PhotoInfo> photos;
        private Map<String, Double> wellnessScores;
        private Map<String, Double> ekmanEmotions;
    }

    @Getter @Builder
    public static class EventInfo {
        private String eventId;
        private String todoId;
        private String dateLocal;
        private String title;
        private String description;
        private String startTime;
        private String endTime;
        private String source;
        private String entryId;
        private String createdAt;
        private String updatedAt;
        private String dueDate;
    }
}
