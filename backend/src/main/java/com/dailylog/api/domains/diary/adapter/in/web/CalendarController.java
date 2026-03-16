package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Calendar", description = "캘린더/할일 API")
@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarUseCase calendarUseCase;

    // TODO: Define endpoints
}
