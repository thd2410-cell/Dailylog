package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CheckinResponse {

    @Getter
    @Builder
    @Schema(description = "체크인 시작 또는 재개 응답")
    public static class Start {
        private UUID sessionId;
        private String entryId;
        private LocalDate sessionDate;
        private String status;
        private int turnCount;
        private int turnLimit;
    }

    @Getter
    @Builder
    @Schema(description = "다음 질문 응답")
    public static class NextQuestion {
        private String type;
        private String slot;
        private String question;
        private String inputType;
        private List<String> choices;
        private Map<String, Integer> scale;
        private String reason;
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "답변 제출 응답")
    public static class Answer {
        private boolean ok;
        private int turnCount;
        private String status;
        private int filledCount;
        private String nextSlot;
        private Map<String, String> slotStatus;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 응답")
    public static class Finish {
        private String entryId;
        private DiaryData diary;
        private RecommendationData recommendation;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 후 일기 요약")
    public static class DiaryData {
        private String title;
        private String content;
        private List<String> tags;
        private Map<String, Double> moodVector;
        private String dominantEmotion;
        private Map<String, Double> ekmanEmotions;
        private Map<String, Double> wellnessMetrics;
        private Map<String, Object> tomorrowAction;
        private List<String> highlights;
        private List<String> challenges;
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 후 추천 요약")
    public static class RecommendationData {
        private Integer recId;
        private Integer activityId;
        private String title;
        private String description;
        private String selectedAxis;
        private String reasonText;
    }

    @Getter
    @Builder
    @Schema(description = "어제 추출 일정 조회 응답")
    public static class YesterdayTodos {
        private String date;
        private List<TodoSummary> todos;
        private Map<String, Object> tomorrowAction;
        private boolean alreadyRated;
    }

    @Getter
    @Builder
    @Schema(description = "추출 일정 요약")
    public static class TodoSummary {
        private Integer todoId;
        private String content;
        private String dueDate;
    }
}
