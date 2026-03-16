package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Feedback", description = "추천 피드백 API")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackUseCase feedbackUseCase;

    @Operation(summary = "오늘의 추천 3개")
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<FeedbackResponse.TodayRecommendations>> getToday(
            @RequestParam(required = false) String dateLocal) {
        UUID userId = SecurityUtils.currentUserId();
        FeedbackResponse.TodayRecommendations result = feedbackUseCase.getToday(userId, dateLocal);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "추천 평가 (1~5점)")
    @PostMapping("/rate")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> rate(
            @RequestBody FeedbackRequest.Rate request) {
        UUID userId = SecurityUtils.currentUserId();
        feedbackUseCase.rate(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "활동 완료 표시")
    @PostMapping("/complete")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> complete(
            @RequestBody FeedbackRequest.Complete request) {
        UUID userId = SecurityUtils.currentUserId();
        feedbackUseCase.complete(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}
