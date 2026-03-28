package com.dailylog.api.domains.diary.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class TodoItem {
    private Integer todoId;
    private UUID userId;
    private UUID sessionId;
    private String content;
    private OffsetDateTime dueDate;
    private String googleEventId;
    private String status;
    private OffsetDateTime decisionAt;
    private Boolean isCompleted;
    private OffsetDateTime completedAt;
    private Integer activityId;
    private Integer recommendedRecId;
    private String todoType;
}
