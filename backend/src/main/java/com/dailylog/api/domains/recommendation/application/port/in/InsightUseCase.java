package com.dailylog.api.domains.recommendation.application.port.in;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.InsightResponse;

import java.util.UUID;

public interface InsightUseCase {
    InsightResponse.GraphData getGraph(UUID userId, String range);
}
