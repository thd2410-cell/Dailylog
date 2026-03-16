package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.BanditStatPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.BanditStat;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.external.ai.AiServerClient;
import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
import com.dailylog.api.infrastructure.observability.ApiMetrics;
import com.dailylog.api.infrastructure.redis.RateLimitService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final BanditStatPort banditStatPort;
    private final DailyInsightPort dailyInsightPort;
    private final ConversationSessionPort sessionPort;
    private final AiServerClient aiServerClient;
    private final RateLimitService rateLimitService;
    private final ApiMetrics apiMetrics;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final int TOP_K = 3;

    @Override
    @Transactional
    public FeedbackResponse.TodayRecommendations getToday(UUID userId, String dateLocal) {
        RateLimitService.RateLimitResult rateLimit = rateLimitService.check(userId, RateLimitService.LimitKey.FEEDBACK);
        if (!rateLimit.isAllowed()) {
            apiMetrics.recordRateLimitHit("FEEDBACK");
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }

        // Redis 캐시 확인
        String cacheKey = String.format("rec:%s:%s", userId, dateLocal != null ? dateLocal : LocalDate.now());
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, FeedbackResponse.TodayRecommendations.class);
            } catch (JsonProcessingException e) {
                // 캐시 파싱 실패 시 계속 진행
            }
        }

        // 최신 DailyInsight에서 selectedAxis 가져오기
        DailyInsight latestInsight = dailyInsightPort.findLatestByUserId(userId).orElse(null);
        String selectedAxis = latestInsight != null ? latestInsight.getSelectedAxis() : "AXIS_EMOTIONAL";

        Map<String, Double> wellnessScores = null;
        if (latestInsight != null) {
            wellnessScores = parseJsonMap(latestInsight.getWellnessScoresJson());
        }

        // Thompson Sampling: 해당 축의 활동들에서 Beta 분포 샘플링
        List<ActivityCatalog> activities = activityCatalogPort.findByTargetAxis(selectedAxis);
        List<BanditStat> stats = banditStatPort.findBySelectedAxis(selectedAxis);

        Map<Integer, BanditStat> statMap = new HashMap<>();
        for (BanditStat stat : stats) {
            statMap.put(stat.getActivityId(), stat);
        }

        List<Map.Entry<ActivityCatalog, Double>> scored = new ArrayList<>();
        for (ActivityCatalog activity : activities) {
            BanditStat stat = statMap.get(activity.getActivityId());
            double alpha = (stat != null ? stat.getSuccessCount() : 0) + 1.0;
            double beta = (stat != null ? stat.getFailureCount() : 0) + 1.0;
            double sample = sampleBeta(alpha, beta);
            scored.add(Map.entry(activity, sample));
        }

        scored.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<ActivityCatalog> topActivities = scored.stream()
                .limit(TOP_K)
                .map(Map.Entry::getKey)
                .toList();

        // 세션 찾기 (오늘 또는 최신)
        LocalDate date = dateLocal != null ? LocalDate.parse(dateLocal) : LocalDate.now();
        ConversationSession session = sessionPort.findByUserIdAndSessionDate(userId, date).orElse(null);
        Integer sessionId = session != null ? session.getSessionId() : null;

        // Recommendation 저장 + 응답 구성
        List<FeedbackResponse.RecommendationItem> items = new ArrayList<>();
        for (ActivityCatalog activity : topActivities) {
            Recommendation rec = new Recommendation();
            rec.setUserId(userId);
            rec.setSessionId(sessionId);
            rec.setActivityId(activity.getActivityId());
            recommendationPort.save(rec);

            items.add(FeedbackResponse.RecommendationItem.builder()
                    .recId(rec.getRecId())
                    .activityId(activity.getActivityId())
                    .title(activity.getTitle())
                    .description(activity.getDescription())
                    .targetAxis(activity.getTargetAxis())
                    .build());
        }

        apiMetrics.recordRecommendationServed();

        // AI 인사이트 텍스트 가져오기
        String insightText = null;
        try {
            AiResponse.Insight aiInsight = aiServerClient.getInsight(
                    AiRequest.Insight.builder()
                            .userId(userId.toString())
                            .selectedAxis(selectedAxis)
                            .wellnessScores(wellnessScores)
                            .build());
            if (aiInsight != null) {
                insightText = aiInsight.getText();
            }
        } catch (Exception e) {
            log.warn("AI 인사이트 텍스트 조회 실패: {}", e.getMessage());
        }

        FeedbackResponse.TodayRecommendations result = FeedbackResponse.TodayRecommendations.builder()
                .selectedAxis(selectedAxis)
                .insightText(insightText)
                .recommendations(items)
                .build();

        // Redis 캐싱 (1시간)
        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(result), Duration.ofHours(1));
        } catch (JsonProcessingException e) {
            log.warn("추천 캐시 저장 실패: {}", e.getMessage());
        }

        return result;
    }

    @Override
    @Transactional
    public void rate(UUID userId, FeedbackRequest.Rate request) {
        Recommendation rec = recommendationPort.findById(request.getRecId())
                .orElseThrow(() -> new BusinessException(ErrorCode.REC_NOT_FOUND));

        rec.setFeedbackScore(request.getScore());

        // score >= 4 -> success, score <= 2 -> failure
        boolean isSuccess = request.getScore() >= 4;
        boolean isFailure = request.getScore() <= 2;
        rec.setIsSuccess(isSuccess);
        recommendationPort.update(rec);

        // BanditStat 업데이트
        // 해당 추천의 활동 → 최신 인사이트의 selectedAxis 기준
        DailyInsight insight = dailyInsightPort.findLatestByUserId(userId).orElse(null);
        String axis = insight != null ? insight.getSelectedAxis() : "AXIS_EMOTIONAL";

        BanditStat stat = banditStatPort.findBySelectedAxisAndActivityId(axis, rec.getActivityId())
                .orElse(null);
        if (stat != null) {
            if (isSuccess) {
                stat.setSuccessCount(stat.getSuccessCount() + 1);
            } else if (isFailure) {
                stat.setFailureCount(stat.getFailureCount() + 1);
            }
            banditStatPort.update(stat);
        }
    }

    @Override
    @Transactional
    public void complete(UUID userId, FeedbackRequest.Complete request) {
        Recommendation rec = recommendationPort.findById(request.getRecId())
                .orElseThrow(() -> new BusinessException(ErrorCode.REC_NOT_FOUND));

        rec.setIsSuccess(true);
        recommendationPort.update(rec);

        DailyInsight insight = dailyInsightPort.findLatestByUserId(userId).orElse(null);
        String axis = insight != null ? insight.getSelectedAxis() : "AXIS_EMOTIONAL";

        BanditStat stat = banditStatPort.findBySelectedAxisAndActivityId(axis, rec.getActivityId())
                .orElse(null);
        if (stat != null) {
            stat.setSuccessCount(stat.getSuccessCount() + 1);
            banditStatPort.update(stat);
        }
    }

    private double sampleBeta(double alpha, double beta) {
        // Gamma 분포를 이용한 Beta 분포 샘플링
        double x = sampleGamma(alpha);
        double y = sampleGamma(beta);
        return x / (x + y);
    }

    private double sampleGamma(double shape) {
        // Marsaglia and Tsang's method
        if (shape < 1.0) {
            return sampleGamma(shape + 1.0) * Math.pow(ThreadLocalRandom.current().nextDouble(), 1.0 / shape);
        }
        double d = shape - 1.0 / 3.0;
        double c = 1.0 / Math.sqrt(9.0 * d);
        while (true) {
            double x, v;
            do {
                x = ThreadLocalRandom.current().nextGaussian();
                v = 1.0 + c * x;
            } while (v <= 0);
            v = v * v * v;
            double u = ThreadLocalRandom.current().nextDouble();
            if (u < 1.0 - 0.0331 * (x * x) * (x * x)) return d * v;
            if (Math.log(u) < 0.5 * x * x + d * (1.0 - v + Math.log(v))) return d * v;
        }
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
