package com.dailylog.api.domains.checkin.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class ConversationSession {
    private UUID sessionId;
    private UUID userId;
    private LocalDate sessionDate;
    private String slotStatusJson;
    private Boolean isCompleted;
    private OffsetDateTime updatedAt;
}
