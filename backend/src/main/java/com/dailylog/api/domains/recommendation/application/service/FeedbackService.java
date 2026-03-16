package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.BanditStatPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final BanditStatPort banditStatPort;

    // TODO: Implement use case methods
}
