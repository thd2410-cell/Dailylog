package com.dailylog.api.domains.recommendation.adapter.in.web;

import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Feedback", description = "추천 피드백 API")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackUseCase feedbackUseCase;

    // TODO: Define endpoints
}
