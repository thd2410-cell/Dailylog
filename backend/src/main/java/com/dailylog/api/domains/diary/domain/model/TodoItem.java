package com.dailylog.api.domains.diary.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class TodoItem {
    private Long todoId;
    private UUID userId;
    private UUID sessionId;
    private String content;
    private LocalDate dueDate;
    private String googleEventId;
}
