package com.dailylog.api.domains.checkin.application.port.out;

import com.dailylog.api.domains.checkin.domain.model.ConversationSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationSessionPort {
    Optional<ConversationSession> findByUserIdAndSessionDate(UUID userId, LocalDate sessionDate);
    Optional<ConversationSession> findById(UUID sessionId);
    void save(ConversationSession session);
    void update(ConversationSession session);
    List<ConversationSession> findByUserIdAndDateRange(UUID userId, LocalDate from, LocalDate to);
}
