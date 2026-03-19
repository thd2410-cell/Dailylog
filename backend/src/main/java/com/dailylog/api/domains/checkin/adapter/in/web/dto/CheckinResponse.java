package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CheckinResponse {

    @Getter @Builder
    public static class Start {
        private UUID sessionId;
        private LocalDate sessionDate;
        private String status; // active, finished, generated
        private int turnCount;
        private int turnLimit;
    }

    @Getter @Builder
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

    @Getter @Builder
    public static class Answer {
        private boolean ok;
        private int turnCount;
        private String status;
        private int filledCount;
        private String nextSlot;
        private Map<String, String> slotStatus;
    }

    @Getter @Builder
    public static class Finish {
        private Integer diaryId;
        private String title;
        private String body;
        private List<String> tags;
        private ExtractedTodo extractedTodo;
    }

    @Getter @Builder
    public static class ExtractedTodo {
        private Integer todoId;
        private String content;
        private LocalDateTime dueDate;
        private String status;
    }
}
