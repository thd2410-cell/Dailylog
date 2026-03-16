package com.dailylog.api.domains.checkin.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

public class CheckinRequest {

    @Getter @Setter
    public static class Start {
        // empty - uses authenticated userId
    }

    @Getter @Setter
    public static class Answer {
        private UUID sessionId;
        private String content;
    }

    @Getter @Setter
    public static class Finish {
        private UUID sessionId;
    }
}
