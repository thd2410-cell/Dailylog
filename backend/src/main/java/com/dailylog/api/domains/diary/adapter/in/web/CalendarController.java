package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarUseCase calendarUseCase;

    // TODO: Define endpoints
}
