package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

public class CheckinRequest {

    @Getter @Setter
    public static class Start {
        @JsonAlias({"date_local", "dateLocal"})
        private String dateLocal;
        @JsonAlias({"force_new", "forceNew"})
        private Boolean forceNew;
    }

    @Getter @Setter
    public static class Answer {
        @JsonAlias({"session_id", "sessionId"})
        private UUID sessionId;
        private String slot;
        private String content;
    }

    @Getter @Setter
    public static class Finish {
        @JsonAlias({"session_id", "sessionId"})
        private UUID sessionId;
    }

    @Getter @Setter
    public static class TodoDecision {
        private Boolean registered;
    }
}
