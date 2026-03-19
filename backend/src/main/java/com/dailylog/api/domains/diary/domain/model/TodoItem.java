package com.dailylog.api.domains.diary.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class TodoItem {
    private Integer todoId;
    private UUID userId;
    private Integer sessionId;
    private String content;
    private LocalDateTime dueDate;
    private String googleEventId;
    private String status;
    private LocalDateTime decisionAt;
}
