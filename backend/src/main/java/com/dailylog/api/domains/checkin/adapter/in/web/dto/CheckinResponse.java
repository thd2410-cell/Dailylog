package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
        @JsonProperty("sessionId")
        private UUID sessionId;

        @JsonProperty("entryId")
        private String entryId;

        @JsonProperty("sessionDate")
        private LocalDate sessionDate;

        @JsonProperty("status")
        private String status;

        @JsonProperty("turnCount")
        private int turnCount;

        @JsonProperty("turnLimit")
        private int turnLimit;
    }

    @Getter
    @Builder
    @Schema(description = "다음 질문 응답")
    public static class NextQuestion {
        @JsonProperty("type")
        private String type;

        @JsonProperty("slot")
        private String slot;

        @JsonProperty("question")
        private String question;

        @JsonProperty("inputType")
        private String inputType;

        @JsonProperty("choices")
        private List<String> choices;

        @JsonProperty("scale")
        private Map<String, Integer> scale;

        @JsonProperty("reason")
        private String reason;

        @JsonProperty("modelVersion")
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "답변 제출 응답")
    public static class Answer {
        @JsonProperty("ok")
        private boolean ok;

        @JsonProperty("turnCount")
        private int turnCount;

        @JsonProperty("status")
        private String status;

        @JsonProperty("filledCount")
        private int filledCount;

        @JsonProperty("nextSlot")
        private String nextSlot;

        @JsonProperty("slotStatus")
        private Map<String, String> slotStatus;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 응답")
    public static class Finish {
        @JsonProperty("entryId")
        private String entryId;

        @JsonProperty("diary")
        private DiaryData diary;

        @JsonProperty("recommendation")
        private RecommendationData recommendation;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 후 일기 요약")
    public static class DiaryData {
        @JsonProperty("title")
        private String title;

        @JsonProperty("content")
        private String content;

        @JsonProperty("tags")
        private List<String> tags;

        @JsonProperty("moodVector")
        private Map<String, Double> moodVector;

        @JsonProperty("dominantEmotion")
        private String dominantEmotion;

        @JsonProperty("ekmanEmotions")
        private Map<String, Double> ekmanEmotions;

        @JsonProperty("wellnessMetrics")
        private Map<String, Double> wellnessMetrics;

        @JsonProperty("tomorrowAction")
        private Map<String, Object> tomorrowAction;

        @JsonProperty("highlights")
        private List<String> highlights;

        @JsonProperty("challenges")
        private List<String> challenges;

        @JsonProperty("modelVersion")
        private String modelVersion;
    }

    @Getter
    @Builder
    @Schema(description = "체크인 종료 후 추천 요약")
    public static class RecommendationData {
        @JsonProperty("recId")
        private Integer recId;

        @JsonProperty("activityId")
        private Integer activityId;

        @JsonProperty("title")
        private String title;

        @JsonProperty("description")
        private String description;

        @JsonProperty("selectedAxis")
        private String selectedAxis;

        @JsonProperty("reasonText")
        private String reasonText;
    }

    @Getter
    @Builder
    @Schema(description = "어제 추출 일정 조회 응답")
    public static class YesterdayTodos {
        @JsonProperty("date")
        private String date;

        @JsonProperty("todos")
        private List<TodoSummary> todos;

        @JsonProperty("tomorrowAction")
        private Map<String, Object> tomorrowAction;

        @JsonProperty("alreadyRated")
        private boolean alreadyRated;
    }

    @Getter
    @Builder
    @Schema(description = "추출 일정 요약")
    public static class TodoSummary {
        @JsonProperty("todoId")
        private Integer todoId;

        @JsonProperty("content")
        private String content;

        @JsonProperty("dueDate")
        private String dueDate;
    }
}
