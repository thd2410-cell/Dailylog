package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Calendar", description = "캘린더/할일 API")
@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarUseCase calendarUseCase;

    @Operation(summary = "월간 요약")
    @GetMapping
    public ResponseEntity<ApiResponse<DiaryResponse.MonthSummary>> getMonth(
            @RequestParam String month) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.MonthSummary result = calendarUseCase.getMonth(userId, month);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "일별 상세")
    @GetMapping("/day")
    public ResponseEntity<ApiResponse<DiaryResponse.DayDetail>> getDay(
            @RequestParam String date) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.DayDetail result = calendarUseCase.getDay(userId, LocalDate.parse(date));
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "투두 목록 조회")
    @GetMapping("/events")
    public ResponseEntity<ApiResponse<List<TodoItem>>> listTodos(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        UUID userId = SecurityUtils.currentUserId();
        LocalDate fromDate;
        LocalDate toDate;
        if (date != null) {
            fromDate = LocalDate.parse(date);
            toDate = fromDate;
        } else {
            fromDate = from != null ? LocalDate.parse(from) : LocalDate.now().minusDays(30);
            toDate = to != null ? LocalDate.parse(to) : LocalDate.now().plusDays(30);
        }
        List<TodoItem> result = calendarUseCase.listTodos(userId, fromDate, toDate);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "수동 투두 생성")
    @PostMapping("/events")
    public ResponseEntity<ApiResponse<TodoItem>> createTodo(
            @RequestBody DiaryRequest.CreateTodo request) {
        UUID userId = SecurityUtils.currentUserId();
        TodoItem result = calendarUseCase.createTodo(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "투두 수정")
    @PutMapping("/events/{todoId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> updateTodo(
            @PathVariable Integer todoId,
            @RequestBody DiaryRequest.UpdateTodo request) {
        UUID userId = SecurityUtils.currentUserId();
        calendarUseCase.updateTodo(userId, todoId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "투두 삭제")
    @DeleteMapping("/events/{todoId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> deleteTodo(
            @PathVariable Integer todoId) {
        UUID userId = SecurityUtils.currentUserId();
        calendarUseCase.deleteTodo(userId, todoId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}
