package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.recommendation.application.port.in.InsightUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InsightService implements InsightUseCase {

    private final DailyInsightPort dailyInsightPort;

    // TODO: Implement use case methods
}
