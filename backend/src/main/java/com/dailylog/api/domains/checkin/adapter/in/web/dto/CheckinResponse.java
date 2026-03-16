package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import com.dailylog.api.domains.diary.domain.model.TodoItem;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class CheckinResponse {

    @Getter @Builder
    public static class Start {
        private Integer sessionId;
        private LocalDate sessionDate;
        private String status; // active, finished, generated
        private int turnCount;
        private int turnLimit;
    }

    @Getter @Builder
    public static class NextQuestion {
        private String question;
        private String slot;
    }

    @Getter @Builder
    public static class Answer {
        private String nextSlot;
        private Map<String, String> slotStatus;
        private int filledSlots;
        private boolean sessionCompleted;
    }

    @Getter @Builder
    public static class Finish {
        private Integer diaryId;
        private String title;
        private String body;
        private List<String> tags;
    }

    @Getter @Builder
    public static class YesterdayTodos {
        private List<TodoItem> todos;
    }
}
