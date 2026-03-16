package com.dailylog.api.domains.diary.application.port.in;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.domain.model.TodoItem;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CalendarUseCase {
    DiaryResponse.MonthSummary getMonth(UUID userId, String month);
    DiaryResponse.DayDetail getDay(UUID userId, LocalDate date);
    List<TodoItem> listTodos(UUID userId, LocalDate from, LocalDate to);
    TodoItem createTodo(UUID userId, DiaryRequest.CreateTodo request);
    void updateTodo(UUID userId, Integer todoId, DiaryRequest.UpdateTodo request);
    void deleteTodo(UUID userId, Integer todoId);
}
