package com.dailylog.api.domains.checkin.application.service;

import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.application.port.out.ConversationMessagePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CheckinService implements CheckinUseCase {

    private final ConversationSessionPort conversationSessionPort;
    private final ConversationMessagePort conversationMessagePort;

    // TODO: Implement use case methods
}
