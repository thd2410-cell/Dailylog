package com.dailylog.api.domains.checkin.adapter.in.web;

import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinRequest;
import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinResponse;
import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Checkin", description = "체크인 대화 API")
@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinUseCase checkinUseCase;

    @Operation(summary = "체크인 세션 시작/재개")
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<CheckinResponse.Start>> start(
            @RequestBody(required = false) CheckinRequest.Start request) {
        UUID userId = SecurityUtils.currentUserId();
        if (request == null) request = new CheckinRequest.Start();
        CheckinResponse.Start result = checkinUseCase.start(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "다음 AI 질문 요청")
    @GetMapping("/next")
    public ResponseEntity<ApiResponse<CheckinResponse.NextQuestion>> next(
            @RequestParam Integer sessionId) {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.NextQuestion result = checkinUseCase.next(userId, sessionId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "답변 제출")
    @PostMapping("/answer")
    public ResponseEntity<ApiResponse<CheckinResponse.Answer>> answer(
            @RequestBody CheckinRequest.Answer request) {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.Answer result = checkinUseCase.answer(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "체크인 완료 및 일기 생성")
    @PostMapping("/finish")
    public ResponseEntity<ApiResponse<CheckinResponse.Finish>> finish(
            @RequestBody CheckinRequest.Finish request) {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.Finish result = checkinUseCase.finish(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "어제 투두 조회")
    @GetMapping("/yesterday-todos")
    public ResponseEntity<ApiResponse<CheckinResponse.YesterdayTodos>> yesterdayTodos() {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.YesterdayTodos result = checkinUseCase.yesterdayTodos(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
