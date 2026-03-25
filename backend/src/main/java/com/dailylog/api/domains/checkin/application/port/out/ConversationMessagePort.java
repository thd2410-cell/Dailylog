package com.dailylog.api.domains.checkin.application.port.out;

import com.dailylog.api.domains.checkin.domain.model.ConversationMessage;

import java.util.List;
import java.util.UUID;

public interface ConversationMessagePort {
    List<ConversationMessage> findBySessionIdOrderByCreatedAt(UUID sessionId);
    int countBySessionId(UUID sessionId);
    void save(ConversationMessage message);
}
