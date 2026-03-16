package com.dailylog.api.domains.diary.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

public class DiaryResponse {

    @Getter @Builder
    public static class Detail {
        private Long diaryId;
        private String title;
        private String body;
        private List<String> tags;
        private List<String> highlights;
        private List<String> challenges;
        private LocalDateTime createdAt;
    }

    @Getter @Builder
    public static class PhotoInfo {
        private Long photoId;
        private String imageUrl;
        private Integer displayOrder;
    }

    @Getter @Builder
    public static class CalendarDay {
        private String date;
        private boolean hasDiary;
        private String title;
    }
}
