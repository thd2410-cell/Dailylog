package com.dailylog.api.domains.checkin.application.port.in;

import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinRequest;
import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public interface CheckinUseCase {
    CheckinResponse.Start start(UUID userId, CheckinRequest.Start request);
    CheckinResponse.NextQuestion next(UUID userId, UUID sessionId);
    CheckinResponse.Answer answer(UUID userId, CheckinRequest.Answer request);
    CheckinResponse.Finish finish(UUID userId, CheckinRequest.Finish request);
    CheckinResponse.YesterdayTodos getYesterdayTodos(UUID userId);
    void recordTodoDecision(UUID userId, Integer todoId, CheckinRequest.TodoDecision request);
}
