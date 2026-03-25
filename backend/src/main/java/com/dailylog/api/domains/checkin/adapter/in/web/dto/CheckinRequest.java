package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

public class CheckinRequest {

    @Getter @Setter
    public static class Start {
        private String dateLocal;
        private Boolean forceNew;
    }

    @Getter @Setter
    public static class Answer {
        private UUID sessionId;
        private String slot;
        private String content;
    }

    @Getter @Setter
    public static class Finish {
        private UUID sessionId;
    }

    @Getter @Setter
    public static class TodoDecision {
        private Boolean registered;
    }
}
