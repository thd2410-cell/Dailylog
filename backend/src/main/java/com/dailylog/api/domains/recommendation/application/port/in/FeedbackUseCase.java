package com.dailylog.api.domains.recommendation.application.port.in;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;

import java.util.UUID;

public interface FeedbackUseCase {
    FeedbackResponse.TodayRecommendation getToday(UUID userId, String dateLocal);
    FeedbackResponse.PendingStatus getPending(UUID userId);
    void rate(UUID userId, FeedbackRequest.Rate request);
    void generateRecommendation(UUID userId, UUID sessionId);
    void measurePreviousEffect(UUID userId);
}
