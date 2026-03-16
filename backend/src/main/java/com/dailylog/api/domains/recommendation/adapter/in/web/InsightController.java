package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.application.port.in.InsightUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/insight")
@RequiredArgsConstructor
public class InsightController {

    private final InsightUseCase insightUseCase;

    // TODO: Define endpoints
}
