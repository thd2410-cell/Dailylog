package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class CheckinResponse {

    @Getter @Builder
    public static class Start {
        private Integer sessionId;
        private String entryId;
        private LocalDate sessionDate;
        private String status; // active, finished, generated
        private int turnCount;
        private int turnLimit;
    }

    @Getter @Builder
    public static class NextQuestion {
        private String type;
        private String question;
        private String slot;
        private String inputType;
        private List<String> choices;
        private Map<String, Integer> scale;
        private String reason;
        private String modelVersion;
    }

    @Getter @Builder
    public static class Answer {
        private boolean ok;
        private int turnCount;
        private String status;
        private int filledCount;
        private String nextSlot;
        private Map<String, String> slotStatus;
        private int filledSlots;
        private boolean sessionCompleted;
    }

    @Getter @Builder
    public static class Finish {
        private Integer diaryId;
        private String entryId;
        private String title;
        private String body;
        private List<String> tags;
        private DiaryPayload diary;
        private ExtractedTodo extractedTodo;
    }

    @Getter @Builder
    public static class DiaryPayload {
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

    @Getter @Builder
    public static class ExtractedTodo {
        private Integer todoId;
        private String content;
        private LocalDateTime dueDate;
        private String status;
    }

    @Getter @Builder
    public static class YesterdayTodos {
        private String date;
        private List<TodoSummary> todos;
        private Map<String, Object> tomorrowAction;
        private boolean alreadyRated;
    }

    @Getter @Builder
    public static class TodoSummary {
        private Integer todoId;
        private String content;
        private String dueDate;
    }
}
