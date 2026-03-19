package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.BanditStatPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationFeedbackPort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.BanditStat;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationFeedback;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final LocalTime BUSINESS_DAY_START = LocalTime.of(5, 0);
    private static final int CANDIDATE_LIMIT = 5;
    private static final int MIN_DIARY_COUNT_FOR_PERSONAL = 5;
    private static final int MIN_FEEDBACK_COUNT_FOR_PERSONAL = 3;
    private static final double NEUTRAL_THRESHOLD = 0.5d;
    private static final int SUCCESS_SCORE_THRESHOLD = 7;

    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final BanditStatPort banditStatPort;
    private final DailyInsightPort dailyInsightPort;
    private final ConversationSessionPort sessionPort;
    private final DiaryPort diaryPort;
    private final RecommendationFeedbackPort recommendationFeedbackPort;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse.TodayRecommendation getToday(UUID userId, String dateLocal) {
        LocalDate targetDate = dateLocal != null && !dateLocal.isBlank()
                ? LocalDate.parse(dateLocal)
                : currentBusinessDate();

        Recommendation recommendation = recommendationPort.findByUserIdAndSessionDate(userId, targetDate).orElse(null);
        return recommendation != null ? toTodayRecommendation(recommendation) : null;
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackResponse.PendingStatus getPending(UUID userId) {
        LocalDate targetDate = currentBusinessDate().minusDays(1);
        Recommendation recommendation = recommendationPort.findByUserIdAndSessionDate(userId, targetDate).orElse(null);

        boolean pending = recommendation != null && recommendation.getFeedbackScore() == null;
        return FeedbackResponse.PendingStatus.builder()
                .pending(pending)
                .yesterdayRecId(pending ? recommendation.getRecId() : null)
                .build();
    }

    @Override
    @Transactional
    public void rate(UUID userId, FeedbackRequest.Rate request) {
        validateRateRequest(request);

        LocalDate targetDate = currentBusinessDate().minusDays(1);
        Recommendation recommendation = recommendationPort.findByUserIdAndSessionDate(userId, targetDate)
                .orElseThrow(() -> new BusinessException(ErrorCode.REC_NOT_FOUND));

        if (!recommendation.getRecId().equals(request.getRecId())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        if (recommendation.getFeedbackScore() != null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        recommendation.setFeedbackScore(request.getScore());
        recommendation.setIsSuccess(request.getScore() >= SUCCESS_SCORE_THRESHOLD);
        recommendationPort.update(recommendation);

        RecommendationFeedback feedback = new RecommendationFeedback();
        feedback.setRecommendationId(recommendation.getRecId());
        feedback.setFeedbackScore010(request.getScore());
        feedback.setRewardBinary(recommendation.getIsSuccess());
        feedback.setCreatedAt(LocalDateTime.now(KST));
        recommendationFeedbackPort.save(feedback);

        BanditStat stat = banditStatPort.findBySelectedAxisAndActivityId(
                recommendation.getSelectedAxis(),
                recommendation.getActivityId()
        ).orElseGet(() -> createInitialBanditStat(recommendation.getSelectedAxis(), recommendation.getActivityId()));

        if (recommendation.getIsSuccess()) {
            stat.setSuccessCount(stat.getSuccessCount() + 1);
        } else {
            stat.setFailureCount(stat.getFailureCount() + 1);
        }
        stat.setAlpha(stat.getSuccessCount() + 1.0);
        stat.setBeta(stat.getFailureCount() + 1.0);
        stat.setUpdatedAt(LocalDateTime.now(KST));

        if (stat.getStatId() == null) {
            banditStatPort.save(stat);
        } else {
            banditStatPort.update(stat);
        }
    }

    @Override
    @Transactional
    public void generateRecommendation(UUID userId, Integer sessionId) {
        if (!recommendationPort.findByUserIdAndSessionId(userId, sessionId).isEmpty()) {
            return;
        }

        ConversationSession session = sessionPort.findById(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKIN_SESSION_NOT_FOUND));
        DailyInsight insight = dailyInsightPort.findBySessionId(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR));

        Map<String, Double> sixStateScores = parseJsonMap(
                insight.getSixStateScoresJson() != null ? insight.getSixStateScoresJson() : insight.getWellnessScoresJson()
        );
        String selectedAxis = resolveSelectedAxis(insight, sixStateScores);
        String sourceType = resolveSourceType(userId, insight);
        List<Integer> candidateIds = recallCandidateIds(userId, selectedAxis, sourceType);
        ActivityCatalog selectedActivity = pickFinalActivity(selectedAxis, candidateIds);

        Recommendation recommendation = new Recommendation();
        recommendation.setUserId(userId);
        recommendation.setSessionId(session.getSessionId());
        recommendation.setSelectedAxis(selectedAxis);
        recommendation.setSourceType(sourceType);
        recommendation.setCandidateIdsJson(toJson(candidateIds));
        recommendation.setActivityId(selectedActivity.getActivityId());
        recommendation.setReasonText(buildReasonText(sourceType, selectedAxis, selectedActivity));
        recommendationPort.save(recommendation);
    }

    private void validateRateRequest(FeedbackRequest.Rate request) {
        if (request == null || request.getRecId() == null || request.getScore() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        if (request.getScore() < 1 || request.getScore() > 10) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
    }

    private String resolveSelectedAxis(DailyInsight insight, Map<String, Double> sixStateScores) {
        if (insight.getSelectedAxis() != null && !insight.getSelectedAxis().isBlank()) {
            return normalizeAxisCode(insight.getSelectedAxis());
        }
        String fallbackAxis = sixStateScores.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("AXIS_EMOTIONAL");
        return normalizeAxisCode(fallbackAxis);
    }

    private String resolveSourceType(UUID userId, DailyInsight insight) {
        boolean hasPersonalHistory = diaryPort.countByUserId(userId) >= MIN_DIARY_COUNT_FOR_PERSONAL
                && recommendationPort.countRatedByUserId(userId) >= MIN_FEEDBACK_COUNT_FOR_PERSONAL;
        if (!hasPersonalHistory) {
            return "cohort_based";
        }

        double neutral = parseJsonMap(insight.getEkmanEmotionsJson()).getOrDefault("neutral", 0.0d);
        return neutral >= NEUTRAL_THRESHOLD ? "personal_rag" : "cohort_based";
    }

    private List<Integer> recallCandidateIds(UUID userId, String selectedAxis, String sourceType) {
        LinkedHashSet<Integer> candidateIds = new LinkedHashSet<>();

        List<Integer> recalled = "personal_rag".equals(sourceType)
                ? recommendationPort.findTopActivityIdsByUserAndAxis(userId, selectedAxis, CANDIDATE_LIMIT)
                : recommendationPort.findTopActivityIdsByAxis(selectedAxis, CANDIDATE_LIMIT);
        candidateIds.addAll(recalled);

        for (ActivityCatalog activity : activityCatalogPort.findByTargetAxis(selectedAxis)) {
            if (candidateIds.size() >= CANDIDATE_LIMIT) {
                break;
            }
            candidateIds.add(activity.getActivityId());
        }

        return new ArrayList<>(candidateIds);
    }

    private ActivityCatalog pickFinalActivity(String selectedAxis, List<Integer> candidateIds) {
        Map<Integer, BanditStat> statMap = new HashMap<>();
        for (BanditStat stat : banditStatPort.findBySelectedAxis(selectedAxis)) {
            statMap.put(stat.getActivityId(), stat);
        }

        ActivityCatalog bestActivity = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Integer activityId : candidateIds) {
            ActivityCatalog activity = activityCatalogPort.findById(activityId).orElse(null);
            if (activity == null) {
                continue;
            }
            BanditStat stat = statMap.get(activityId);
            double alpha = stat != null && stat.getAlpha() != null ? stat.getAlpha() : ((stat != null ? stat.getSuccessCount() : 0) + 1.0);
            double beta = stat != null && stat.getBeta() != null ? stat.getBeta() : ((stat != null ? stat.getFailureCount() : 0) + 1.0);
            double sampled = sampleBeta(alpha, beta);
            if (sampled > bestScore) {
                bestScore = sampled;
                bestActivity = activity;
            }
        }

        if (bestActivity != null) {
            return bestActivity;
        }

        return activityCatalogPort.findByTargetAxis(selectedAxis).stream()
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR));
    }

    private BanditStat createInitialBanditStat(String selectedAxis, Integer activityId) {
        BanditStat stat = new BanditStat();
        stat.setSelectedAxis(selectedAxis);
        stat.setActivityId(activityId);
        stat.setSuccessCount(0);
        stat.setFailureCount(0);
        stat.setAlpha(1.0);
        stat.setBeta(1.0);
        stat.setUpdatedAt(LocalDateTime.now(KST));
        return stat;
    }

    private FeedbackResponse.TodayRecommendation toTodayRecommendation(Recommendation recommendation) {
        ActivityCatalog activity = activityCatalogPort.findById(recommendation.getActivityId())
                .orElseThrow(() -> new BusinessException(ErrorCode.REC_NOT_FOUND));

        return FeedbackResponse.TodayRecommendation.builder()
                .recId(recommendation.getRecId())
                .activityId(activity.getActivityId())
                .title(activity.getTitle())
                .description(activity.getDescription())
                .selectedAxis(recommendation.getSelectedAxis())
                .reasonText(recommendation.getReasonText())
                .build();
    }

    private String buildReasonText(String sourceType, String selectedAxis, ActivityCatalog activity) {
        if ("personal_rag".equals(sourceType)) {
            return "과거 반응 패턴을 바탕으로 " + selectedAxis + " 축에 맞는 활동으로 " + activity.getTitle() + "을 추천합니다.";
        }
        return "오늘의 부족 축인 " + selectedAxis + "을 보완하기 위해 " + activity.getTitle() + "을 추천합니다.";
    }

    private LocalDate currentBusinessDate() {
        LocalDateTime now = LocalDateTime.now(KST);
        return now.toLocalTime().isBefore(BUSINESS_DAY_START)
                ? now.toLocalDate().minusDays(1)
                : now.toLocalDate();
    }

    private String normalizeAxisCode(String axis) {
        if (axis == null || axis.isBlank()) {
            return "AXIS_EMOTIONAL";
        }

        String normalized = axis.trim().toUpperCase().replace('-', '_');
        return switch (normalized) {
            case "AXIS_PHYSICAL", "PHYSICAL", "VITALITY" -> "AXIS_PHYSICAL";
            case "AXIS_EMOTIONAL", "EMOTIONAL", "STABILITY" -> "AXIS_EMOTIONAL";
            case "AXIS_SOCIAL", "SOCIAL", "CONNECTION" -> "AXIS_SOCIAL";
            case "AXIS_INTELLECTUAL", "INTELLECTUAL", "ACHIEVEMENT" -> "AXIS_INTELLECTUAL";
            case "AXIS_SPIRITUAL", "SPIRITUAL", "EASE" -> "AXIS_SPIRITUAL";
            case "AXIS_OCCUPATIONAL", "OCCUPATIONAL", "JOY" -> "AXIS_OCCUPATIONAL";
            default -> "AXIS_EMOTIONAL";
        };
    }

    private double sampleBeta(double alpha, double beta) {
        double x = sampleGamma(alpha);
        double y = sampleGamma(beta);
        return x / (x + y);
    }

    private double sampleGamma(double shape) {
        if (shape < 1.0) {
            return sampleGamma(shape + 1.0) * Math.pow(ThreadLocalRandom.current().nextDouble(), 1.0 / shape);
        }
        double d = shape - 1.0 / 3.0;
        double c = 1.0 / Math.sqrt(9.0 * d);
        while (true) {
            double x;
            double v;
            do {
                x = ThreadLocalRandom.current().nextGaussian();
                v = 1.0 + c * x;
            } while (v <= 0);
            v = v * v * v;
            double u = ThreadLocalRandom.current().nextDouble();
            if (u < 1.0 - 0.0331 * (x * x) * (x * x)) {
                return d * v;
            }
            if (Math.log(u) < 0.5 * x * x + d * (1.0 - v + Math.log(v))) {
                return d * v;
            }
        }
    }

    private Map<String, Double> parseJsonMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse json map: {}", e.getMessage());
            return Map.of();
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }
}
