package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Feedback", description = "추천 조회 및 평점 API")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackUseCase feedbackUseCase;

    @Operation(
            summary = "오늘 추천 조회",
            description = "오늘 체크인과 개인 반응 이력을 반영해 생성된 개인화 추천 1건을 조회합니다. 추천이 없으면 data는 null입니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @Content)
    })
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<FeedbackResponse.TodayRecommendation>> getToday(
            @Parameter(description = "조회 기준 날짜. 생략 시 오늘 영업일 기준", example = "2026-03-20")
            @RequestParam(name = "date_local", required = false) String dateLocal) {
        UUID userId = SecurityUtils.currentUserId();
        FeedbackResponse.TodayRecommendation result = feedbackUseCase.getToday(userId, dateLocal);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(
            summary = "전날 추천 평가 대기 여부 조회",
            description = "오전 5시 영업일 기준으로 전날 추천이 아직 평가되지 않았는지 확인합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @Content)
    })
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<FeedbackResponse.PendingStatus>> getPending() {
        UUID userId = SecurityUtils.currentUserId();
        FeedbackResponse.PendingStatus result = feedbackUseCase.getPending(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(
            summary = "전날 추천 별점 평가",
            description = "전날 추천 1건에 대해 1~10점 평가를 입력합니다. 평가 결과는 이후 개인화 추천과 밴딧 통계에 반영됩니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "평가 등록 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 입력 또는 중복 평가 시도", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "전날 추천 없음", content = @Content)
    })
    @PostMapping("/rate")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> rate(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "평가할 추천 ID와 1~10 점수",
                    required = true,
                    content = @Content(schema = @Schema(implementation = FeedbackRequest.Rate.class))
            )
            @RequestBody FeedbackRequest.Rate request) {
        UUID userId = SecurityUtils.currentUserId();
        feedbackUseCase.rate(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}
