package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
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

import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@Tag(name = "Calendar", description = "일기/인사이트 캘린더 조회 API")
@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarUseCase calendarUseCase;

    @Operation(summary = "월간 요약 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<DiaryResponse.MonthSummary>> getMonth(
            @RequestParam String month) {
        if (month == null || !month.matches("\\d{4}-\\d{2}")) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.MonthSummary result = calendarUseCase.getMonth(userId, month);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "일별 상세 조회")
    @GetMapping("/day")
    public ResponseEntity<ApiResponse<DiaryResponse.DayDetail>> getDay(
            @RequestParam String date) {
        UUID userId = SecurityUtils.currentUserId();
        try {
            DiaryResponse.DayDetail result = calendarUseCase.getDay(userId, LocalDate.parse(date));
            return ResponseEntity.ok(ApiResponse.ok(result));
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
    }
}
