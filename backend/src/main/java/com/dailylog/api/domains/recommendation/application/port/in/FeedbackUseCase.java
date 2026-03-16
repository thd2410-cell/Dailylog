package com.dailylog.api.domains.recommendation.application.port.in;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;

import java.util.UUID;

public interface FeedbackUseCase {
    FeedbackResponse.TodayRecommendations getToday(UUID userId, String dateLocal);
    void rate(UUID userId, FeedbackRequest.Rate request);
    void complete(UUID userId, FeedbackRequest.Complete request);
}
