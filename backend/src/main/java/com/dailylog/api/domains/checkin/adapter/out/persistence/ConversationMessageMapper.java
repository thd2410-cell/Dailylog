package com.dailylog.api.domains.checkin.adapter.out.persistence;

import com.dailylog.api.domains.checkin.application.port.out.ConversationMessagePort;
import com.dailylog.api.domains.checkin.domain.model.ConversationMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface ConversationMessageMapper extends ConversationMessagePort {
    @Override
    List<ConversationMessage> findBySessionIdOrderByCreatedAt(UUID sessionId);

    @Override
    int countBySessionId(UUID sessionId);

    @Override
    void save(ConversationMessage message);
}
