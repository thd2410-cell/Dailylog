package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CalendarService implements CalendarUseCase {

    private final TodoItemPort todoItemPort;

    // TODO: Implement use case methods
}
