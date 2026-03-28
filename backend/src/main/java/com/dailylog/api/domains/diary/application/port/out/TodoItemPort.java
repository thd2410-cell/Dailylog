package com.dailylog.api.domains.diary.application.port.out;

import com.dailylog.api.domains.diary.domain.model.TodoItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoItemPort {
    List<TodoItem> findByUserIdAndDateRange(UUID userId, LocalDate from, LocalDate to);
    List<TodoItem> findByUserIdAndSessionId(UUID userId, UUID sessionId);
    Optional<TodoItem> findById(Integer todoId);
    Optional<TodoItem> findByRecommendedRecId(Integer recId);
    void save(TodoItem todoItem);
    void update(TodoItem todoItem);
    void toggleComplete(Integer todoId);
    void deleteById(Integer todoId);
}
