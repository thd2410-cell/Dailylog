package com.dailylog.api.global.external.ai;

import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
import com.dailylog.api.infrastructure.observability.ApiMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiServerClient {

    @Value("${ai.server.url}")
    private String aiServerUrl;

    private final ApiMetrics apiMetrics;

    private WebClient webClient;

    @SuppressWarnings("removal")
    @PostConstruct
    void init() {
        ObjectMapper snakeCaseMapper = new ObjectMapper()
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(config -> {
                    config.defaultCodecs().maxInMemorySize(2 * 1024 * 1024);
                    config.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(snakeCaseMapper));
                    config.defaultCodecs().jackson2JsonDecoder(new Jackson2JsonDecoder(snakeCaseMapper));
                })
                .build();

        this.webClient = WebClient.builder()
                .baseUrl(aiServerUrl)
                .exchangeStrategies(strategies)
                .build();
    }

    public AiResponse.CheckinNext checkinNext(AiRequest.CheckinNext request) {
        long start = System.currentTimeMillis();
        try {
            AiResponse.CheckinNext result = webClient.post()
                    .uri("/ai/checkin/next")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiResponse.CheckinNext.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
            apiMetrics.recordAiCall("/ai/checkin/next", true, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            apiMetrics.recordAiCall("/ai/checkin/next", false, System.currentTimeMillis() - start);
            log.error("AI checkinNext 호출 실패: {}", e.getMessage());
            return null;
        }
    }

    public AiResponse.DiaryGenerate diaryGenerate(AiRequest.DiaryGenerate request) {
        long start = System.currentTimeMillis();
        try {
            AiResponse.DiaryGenerate result = webClient.post()
                    .uri("/ai/diary/generate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiResponse.DiaryGenerate.class)
                    .timeout(Duration.ofSeconds(60))
                    .retryWhen(Retry.backoff(1, Duration.ofSeconds(2)))
                    .block();
            apiMetrics.recordAiCall("/ai/diary/generate", true, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            apiMetrics.recordAiCall("/ai/diary/generate", false, System.currentTimeMillis() - start);
            log.error("AI diaryGenerate 호출 실패: {}", e.getMessage());
            return null;
        }
    }

    public AiResponse.Insight getInsight(AiRequest.Insight request) {
        long start = System.currentTimeMillis();
        try {
            AiResponse.Insight result = webClient.post()
                    .uri("/ai/insight/text")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiResponse.Insight.class)
                    .timeout(Duration.ofSeconds(20))
                    .block();
            apiMetrics.recordAiCall("/ai/insight/text", true, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            apiMetrics.recordAiCall("/ai/insight/text", false, System.currentTimeMillis() - start);
            log.error("AI getInsight 호출 실패: {}", e.getMessage());
            return null;
        }
    }

    public AiResponse.RecommendationMessage getRecommendationMessage(AiRequest.RecommendationMessage request) {
        long start = System.currentTimeMillis();
        try {
            AiResponse.RecommendationMessage result = webClient.post()
                    .uri("/ai/feedback/message")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiResponse.RecommendationMessage.class)
                    .timeout(Duration.ofSeconds(20))
                    .block();
            apiMetrics.recordAiCall("/ai/feedback/message", true, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            apiMetrics.recordAiCall("/ai/feedback/message", false, System.currentTimeMillis() - start);
            log.error("AI getRecommendationMessage 호출 실패: {}", e.getMessage());
            return null;
        }
    }

    public AiResponse.Embed embedEntry(AiRequest.Embed request) {
        long start = System.currentTimeMillis();
        try {
            AiResponse.Embed result = webClient.post()
                    .uri("/ai/embed/entry")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiResponse.Embed.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            apiMetrics.recordAiCall("/ai/embed/entry", true, System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            apiMetrics.recordAiCall("/ai/embed/entry", false, System.currentTimeMillis() - start);
            log.error("AI embedEntry 호출 실패: {}", e.getMessage());
            return null;
        }
    }
}
