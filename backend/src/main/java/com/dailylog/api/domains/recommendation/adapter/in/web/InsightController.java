package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.InsightResponse;
import com.dailylog.api.domains.recommendation.application.port.in.InsightUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Insight", description = "인사이트/통계 API")
@RestController
@RequestMapping("/insight")
@RequiredArgsConstructor
public class InsightController {

    private final InsightUseCase insightUseCase;

    @Operation(summary = "웰니스 시계열 그래프 데이터")
    @GetMapping("/graph")
    public ResponseEntity<ApiResponse<InsightResponse.GraphData>> getGraph(
            @RequestParam(defaultValue = "week") String range) {
        UUID userId = SecurityUtils.currentUserId();
        InsightResponse.GraphData result = insightUseCase.getGraph(userId, range);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
