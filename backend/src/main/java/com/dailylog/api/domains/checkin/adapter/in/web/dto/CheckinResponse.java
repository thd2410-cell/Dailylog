package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

public class CheckinResponse {

    @Getter @Builder
    public static class Start {
        private UUID sessionId;
        private LocalDate sessionDate;
        private String firstQuestion;
    }

    @Getter @Builder
    public static class Answer {
        private String nextQuestion;
        private String currentSlot;
        private int filledSlots;
    }

    @Getter @Builder
    public static class Finish {
        private Long diaryId;
        private String title;
        private String body;
    }
}
