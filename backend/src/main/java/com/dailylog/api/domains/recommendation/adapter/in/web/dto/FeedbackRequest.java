package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

public class FeedbackRequest {

    @Getter @Setter
    public static class Rate {
        private Long recId;
        private Integer score;
    }

    @Getter @Setter
    public static class Complete {
        private Long recId;
    }
}
