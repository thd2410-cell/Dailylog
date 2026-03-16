package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackUseCase feedbackUseCase;

    // TODO: Define endpoints
}
