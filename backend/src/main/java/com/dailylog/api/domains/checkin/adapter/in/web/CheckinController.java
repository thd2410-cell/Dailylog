package com.dailylog.api.domains.checkin.adapter.in.web;

import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinRequest;
import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinResponse;
import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Checkin", description = "체크인 관련 API")
@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinUseCase checkinUseCase;

    @Operation(summary = "체크인 세션 시작 또는 재개")
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<CheckinResponse.Start>> start(
            @RequestBody(required = false) CheckinRequest.Start request) {
        UUID userId = SecurityUtils.currentUserId();
        if (request == null) {
            request = new CheckinRequest.Start();
        }
        CheckinResponse.Start result = checkinUseCase.start(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "다음 AI 질문 요청")
    @GetMapping("/next")
    public ResponseEntity<ApiResponse<CheckinResponse.NextQuestion>> next(
            @RequestParam(name = "sessionId", required = false) UUID sessionId,
            @RequestParam(name = "session_id", required = false) UUID sessionIdSnake) {
        UUID userId = SecurityUtils.currentUserId();
        UUID resolvedSessionId = sessionId != null ? sessionId : sessionIdSnake;
        if (resolvedSessionId == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        CheckinResponse.NextQuestion result = checkinUseCase.next(userId, resolvedSessionId);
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

    @Operation(
            summary = "체크인 종료 및 일기 생성",
            description = "체크인 종료 후 AI 일기와 인사이트를 생성하고 추천 정보를 함께 반환합니다."
    )
    @PostMapping("/finish")
    public ResponseEntity<ApiResponse<CheckinResponse.Finish>> finish(
            @RequestBody CheckinRequest.Finish request) {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.Finish result = checkinUseCase.finish(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "어제 추출 일정 조회")
    @GetMapping("/yesterday-todos")
    public ResponseEntity<ApiResponse<CheckinResponse.YesterdayTodos>> getYesterdayTodos() {
        UUID userId = SecurityUtils.currentUserId();
        CheckinResponse.YesterdayTodos result = checkinUseCase.getYesterdayTodos(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "추출 일정 등록 여부 처리")
    @PostMapping("/todos/{todoId}/decision")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> recordTodoDecision(
            @PathVariable Integer todoId,
            @RequestBody CheckinRequest.TodoDecision request) {
        UUID userId = SecurityUtils.currentUserId();
        checkinUseCase.recordTodoDecision(userId, todoId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}
