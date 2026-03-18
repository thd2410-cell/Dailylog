package com.dailylog.api.domains.diary.application.port.in;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;

import java.time.LocalDate;
import java.util.UUID;

public interface CalendarUseCase {
    DiaryResponse.MonthSummary getMonth(UUID userId, String month);
    DiaryResponse.DayDetail getDay(UUID userId, LocalDate date);
}
