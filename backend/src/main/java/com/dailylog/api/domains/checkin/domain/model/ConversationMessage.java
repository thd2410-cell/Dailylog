package com.dailylog.api.domains.checkin.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class ConversationMessage {
    private Long messageId;
    private UUID sessionId;
    private String role;
    private String content;
    private LocalDateTime createdAt;
}
