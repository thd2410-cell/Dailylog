package com.dailylog.api.domains.checkin.adapter.out.persistence;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface ConversationSessionMapper extends ConversationSessionPort {
    @Override
    Optional<ConversationSession> findByUserIdAndSessionDate(UUID userId, LocalDate sessionDate);

    @Override
    Optional<ConversationSession> findById(UUID sessionId);

    @Override
    void save(ConversationSession session);

    @Override
    void update(ConversationSession session);

    @Override
    List<ConversationSession> findByUserIdAndDateRange(UUID userId, LocalDate from, LocalDate to);
}
