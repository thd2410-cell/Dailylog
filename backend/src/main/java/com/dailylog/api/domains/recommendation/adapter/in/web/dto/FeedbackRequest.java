package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import lombok.Getter;
import lombok.Setter;

public class FeedbackRequest {

    @Getter @Setter
    public static class Rate {
        private Integer recId;
        private Integer score; // 1~5
    }

    @Getter @Setter
    public static class Complete {
        private Integer recId;
    }
}
