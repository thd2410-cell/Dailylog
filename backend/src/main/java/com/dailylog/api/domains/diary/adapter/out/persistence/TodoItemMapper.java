package com.dailylog.api.domains.diary.adapter.out.persistence;

import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface TodoItemMapper extends TodoItemPort {
    @Override
    List<TodoItem> findByUserIdAndDateRange(UUID userId, LocalDate from, LocalDate to);

    @Override
    List<TodoItem> findByUserIdAndSessionId(UUID userId, UUID sessionId);

    @Override
    Optional<TodoItem> findById(Integer todoId);

    @Override
    Optional<TodoItem> findByRecommendedRecId(Integer recId);

    @Override
    void save(TodoItem todoItem);

    @Override
    void update(TodoItem todoItem);

    @Override
    void toggleComplete(Integer todoId);

    @Override
    void deleteById(Integer todoId);
}
