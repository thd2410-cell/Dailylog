package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.recommendation.adapter.in.web.dto.InsightResponse;
import com.dailylog.api.domains.recommendation.application.port.in.InsightUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InsightService implements InsightUseCase {

    private final DailyInsightPort dailyInsightPort;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public InsightResponse.GraphData getGraph(UUID userId, String range) {
        LocalDate to = LocalDate.now();
        LocalDate from = "month".equalsIgnoreCase(range) ? to.minusDays(30) : to.minusDays(7);

        List<DailyInsight> insights = dailyInsightPort.findByUserIdWithDateRange(userId, from, to);

        List<InsightResponse.Entry> entries = insights.stream()
                .map(insight -> InsightResponse.Entry.builder()
                        .date(insight.getSessionDate() != null ? insight.getSessionDate().toString() : null)
                        .ekmanEmotions(parseJsonMap(insight.getEkmanEmotionsJson()))
                        .wellnessScores(parseJsonMap(insight.getWellnessScoresJson()))
                        .build())
                .toList();

        return InsightResponse.GraphData.builder().entries(entries).build();
    }

    private Map<String, Double> parseJsonMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}
