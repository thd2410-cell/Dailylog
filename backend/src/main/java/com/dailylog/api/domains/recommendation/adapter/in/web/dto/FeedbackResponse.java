package com.dailylog.api.domains.recommendation.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

public class FeedbackResponse {

    @Getter
    @Builder
    @Schema(description = "오늘 개인화 추천 응답")
    public static class TodayRecommendation {
        @Schema(description = "추천 ID", example = "21")
        private Integer recId;

        @Schema(description = "추천 활동 ID", example = "5")
        private Integer activityId;

        @Schema(description = "추천 활동 제목", example = "가벼운 스트레칭")
        private String title;

        @Schema(description = "추천 활동 설명", example = "5분 동안 목과 어깨를 풀어보세요.")
        private String description;

        @Schema(description = "오늘 추천의 기준이 된 축", example = "AXIS_PHYSICAL")
        private String selectedAxis;

        @Schema(
                description = "추천 이유 문구. 축 보완, 과거 유사 상황, 최근 선호 패턴 등을 반영해 생성됩니다.",
                example = "과거 비슷한 날의 반응을 참고해 가벼운 스트레칭을 추천합니다."
        )
        private String reasonText;

        @Schema(
                description = "AI 생성 추천 메시지. 오늘 상태 요약 + 추천 활동 소개 + 기대 효과를 포함합니다.",
                example = "오늘은 성취감이 높았지만 여유가 부족한 하루였네요! \"디지털 디톡스\"를 추천드려요. 잠시 화면을 내려놓으면 마음의 여유를 되찾을 수 있어요."
        )
        private String recommendationMessage;
    }

    @Getter
    @Builder
    @Schema(description = "전날 추천 평가 대기 여부 응답")
    public static class PendingStatus {
        @Schema(description = "전날 추천 평가가 남아 있으면 true", example = "true")
        private boolean pending;

        @Schema(description = "전날 평가해야 하는 추천 ID. 없으면 null", example = "21", nullable = true)
        private Integer yesterdayRecId;
    }
}
