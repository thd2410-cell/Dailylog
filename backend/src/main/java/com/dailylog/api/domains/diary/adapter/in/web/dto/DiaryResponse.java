package com.dailylog.api.domains.diary.adapter.in.web.dto;

import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DiaryResponse {

    @Getter @Builder
    public static class Detail {
        private Integer diaryId;
        private Integer sessionId;
        private String title;
        private String body;
        private List<String> tags;
        private List<String> highlights;
        private List<String> challenges;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter @Builder
    public static class PhotoInfo {
        private Integer photoId;
        private String imageUrl;
        private Integer displayOrder;
        private Integer width;
        private Integer height;
        private Long fileSize;
    }

    @Getter @Builder
    public static class MonthSummary {
        private List<DaySummary> days;
    }

    @Getter @Builder
    public static class DaySummary {
        private String date;
        private boolean hasDiary;
        private String title;
        private String dominantEmotion;
        private Map<String, Double> wellnessScores;
    }

    @Getter @Builder
    public static class DayDetail {
        private String date;
        private Detail diary;
        private List<PhotoInfo> photos;
        private List<TodoItem> todos;
        private Map<String, Double> wellnessScores;
        private Map<String, Double> ekmanEmotions;
    }
}
