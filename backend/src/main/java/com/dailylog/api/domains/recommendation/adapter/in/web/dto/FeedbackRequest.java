package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

public class FeedbackRequest {

    @Getter
    @Setter
    @Schema(description = "추천 별점 평가 요청")
    public static class Rate {
        @Schema(description = "평가할 추천 ID", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer recId;

        @Schema(description = "별점 점수", example = "8", minimum = "1", maximum = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer score;
    }
}
