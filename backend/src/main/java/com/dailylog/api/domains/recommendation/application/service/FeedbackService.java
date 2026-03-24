package com.dailylog.api.domains.recommendation.application.service;

import com.dailylog.api.domains.auth.application.port.out.LoadUserPort;
import com.dailylog.api.domains.auth.domain.model.User;
import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackRequest;
import com.dailylog.api.domains.recommendation.adapter.in.web.dto.FeedbackResponse;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.BanditStatPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationFeedbackPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationImpressionPort;
import com.dailylog.api.domains.recommendation.application.port.out.InterestAxisMappingPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.auth.application.port.out.UserInterestPort;
import com.dailylog.api.domains.auth.domain.model.UserInterest;
import com.dailylog.api.domains.recommendation.domain.model.InterestAxisMapping;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.BanditStat;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationFeedback;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationImpression;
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
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService implements FeedbackUseCase {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final LocalTime BUSINESS_DAY_START = LocalTime.of(5, 0);
    private static final int CANDIDATE_LIMIT = 12;
    private static final int MIN_DIARY_COUNT_FOR_PERSONAL = 5;
    private static final int MIN_FEEDBACK_COUNT_FOR_PERSONAL = 3;
    private static final int SUCCESS_SCORE_THRESHOLD = 7;
    private static final int RECENT_HISTORY_LIMIT = 20;
    private static final double PERSONAL_WEIGHT_MIN = 0.2d;
    private static final double PERSONAL_WEIGHT_MAX = 0.8d;
    private static final Pattern TOKEN_SPLIT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\p{IsIdeographic}]+");

    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final BanditStatPort banditStatPort;
    private final DailyInsightPort dailyInsightPort;
    private final ConversationSessionPort sessionPort;
    private final DiaryPort diaryPort;
    private final TodoItemPort todoItemPort;
    private final RecommendationFeedbackPort recommendationFeedbackPort;
    private final RecommendationImpressionPort recommendationImpressionPort;
    private final InterestAxisMappingPort interestAxisMappingPort;
    private final UserInterestPort userInterestPort;
    private final LoadUserPort loadUserPort;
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
        feedback.setCreatedAt(OffsetDateTime.now(KST));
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
        stat.setUpdatedAt(OffsetDateTime.now(KST));

        if (stat.getStatId() == null) {
            banditStatPort.save(stat);
        } else {
            banditStatPort.update(stat);
        }
    }

    @Override
    @Transactional
    public void generateRecommendation(UUID userId, UUID sessionId) {
        if (!recommendationPort.findByUserIdAndSessionId(userId, sessionId).isEmpty()) {
            return;
        }

        ConversationSession session = sessionPort.findById(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKIN_SESSION_NOT_FOUND));
        DailyInsight insight = dailyInsightPort.findBySessionId(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR));
        Diary diary = diaryPort.findByUserIdAndSessionId(userId, sessionId).orElse(null);
        List<TodoItem> currentTodos = todoItemPort.findByUserIdAndSessionId(userId, sessionId);

        Map<String, Double> sixStateScores = parseJsonMap(
                insight.getSixStateScoresJson() != null ? insight.getSixStateScoresJson() : insight.getWellnessScoresJson()
        );
        String selectedAxis = resolveSelectedAxis(insight, sixStateScores);
        String sourceType = resolveSourceType(userId);
        double personalWeight = resolvePersonalWeight(userId, insight);
        List<Integer> candidateIds = recallCandidateIds(userId, selectedAxis, sourceType);
        ScoredSelection selection = pickFinalActivity(
                userId,
                sessionId,
                selectedAxis,
                personalWeight,
                candidateIds,
                insight,
                diary,
                currentTodos
        );

        Recommendation recommendation = new Recommendation();
        recommendation.setUserId(userId);
        recommendation.setSessionId(session.getSessionId());
        recommendation.setSelectedAxis(selectedAxis);
        recommendation.setSourceType(sourceType);
        recommendation.setCandidateIdsJson(toJson(selection.rankedCandidateIds()));
        recommendation.setActivityId(selection.activity().getActivityId());
        recommendation.setReasonText(buildReasonText(sourceType, selectedAxis, selection));
        recommendationPort.save(recommendation);

        saveImpressions(recommendation, sessionId, selectedAxis, sourceType, selection.candidates());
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
        if (!sixStateScores.isEmpty()) {
            String axis = sixStateScores.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("AXIS_EMOTIONAL");
            return normalizeAxisCode(axis);
        }
        return normalizeAxisCode(insight.getSelectedAxis());
    }

    private String resolveSourceType(UUID userId) {
        boolean hasPersonalHistory = diaryPort.countByUserId(userId) >= MIN_DIARY_COUNT_FOR_PERSONAL
                && recommendationPort.countRatedByUserId(userId) >= MIN_FEEDBACK_COUNT_FOR_PERSONAL;
        return hasPersonalHistory ? "personal_rag" : "cohort_based";
    }

    private double resolvePersonalWeight(UUID userId, DailyInsight insight) {
        boolean hasPersonalHistory = diaryPort.countByUserId(userId) >= MIN_DIARY_COUNT_FOR_PERSONAL
                && recommendationPort.countRatedByUserId(userId) >= MIN_FEEDBACK_COUNT_FOR_PERSONAL;
        if (!hasPersonalHistory) {
            return PERSONAL_WEIGHT_MIN;
        }
        double neutral = parseJsonMap(insight.getEkmanEmotionsJson()).getOrDefault("neutral", 0.0d);
        return Math.max(PERSONAL_WEIGHT_MIN, Math.min(PERSONAL_WEIGHT_MAX, neutral));
    }

    private List<Integer> recallCandidateIds(UUID userId, String selectedAxis, String sourceType) {
        LinkedHashSet<Integer> candidateIds = new LinkedHashSet<>();

        List<Integer> recalled;
        if ("personal_rag".equals(sourceType)) {
            recalled = recommendationPort.findTopActivityIdsByUserAndAxis(userId, selectedAxis, CANDIDATE_LIMIT / 2);
        } else {
            User user = loadUserPort.findById(userId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            AgeBand ageBand = AgeBand.fromBirthDate(user.getBirthDate());
            recalled = recommendationPort.findTopActivityIdsBySegmentAndAxis(
                    userId,
                    selectedAxis,
                    user.getGender(),
                    ageBand.from(),
                    ageBand.to(),
                    user.getJob(),
                    CANDIDATE_LIMIT / 2
            );
            if (recalled.isEmpty()) {
                recalled = recommendationPort.findTopActivityIdsByAxis(selectedAxis, CANDIDATE_LIMIT / 2);
            }
        }
        candidateIds.addAll(recalled);

        for (ActivityCatalog activity : activityCatalogPort.findByTargetAxis(selectedAxis)) {
            if (candidateIds.size() >= CANDIDATE_LIMIT) {
                break;
            }
            candidateIds.add(activity.getActivityId());
        }

        return new ArrayList<>(candidateIds);
    }

    private ScoredSelection pickFinalActivity(
            UUID userId,
            UUID sessionId,
            String selectedAxis,
            double personalWeight,
            List<Integer> candidateIds,
            DailyInsight currentInsight,
            Diary currentDiary,
            List<TodoItem> currentTodos
    ) {
        Map<Integer, BanditStat> statMap = new HashMap<>();
        for (BanditStat stat : banditStatPort.findBySelectedAxis(selectedAxis)) {
            statMap.put(stat.getActivityId(), stat);
        }

        List<Recommendation> recentRated = recommendationPort.findRecentRatedByUserId(userId, RECENT_HISTORY_LIMIT);
        Map<UUID, Recommendation> recommendationBySession = new HashMap<>();
        for (Recommendation recommendation : recentRated) {
            recommendationBySession.put(recommendation.getSessionId(), recommendation);
        }
        List<Diary> recentDiaries = diaryPort.findRecentByUserId(userId, RECENT_HISTORY_LIMIT);
        ContextSignals currentSignals = buildContextSignals(currentDiary, currentInsight, currentTodos, selectedAxis);

        Map<Integer, Double> cohortAvgScores = buildCohortAvgScores(selectedAxis);
        Map<String, Double> interestAxisWeights = buildInterestAxisWeights(userId);

        Set<Integer> recentActivityIds = new HashSet<>();
        Set<String> recentCategories = new HashSet<>();
        List<Recommendation> recentThree = recommendationPort.findRecentRatedByUserId(userId, 3);
        for (Recommendation rec : recentThree) {
            recentActivityIds.add(rec.getActivityId());
            activityCatalogPort.findById(rec.getActivityId())
                    .ifPresent(a -> recentCategories.add(a.getCategory()));
        }

        List<CandidateScore> scoredCandidates = new ArrayList<>();
        for (Integer activityId : candidateIds) {
            ActivityCatalog activity = activityCatalogPort.findById(activityId).orElse(null);
            if (activity == null) {
                continue;
            }

            BanditStat stat = statMap.get(activityId);
            double alpha = stat != null && stat.getAlpha() != null ? stat.getAlpha() : ((stat != null ? stat.getSuccessCount() : 0) + 1.0);
            double beta = stat != null && stat.getBeta() != null ? stat.getBeta() : ((stat != null ? stat.getFailureCount() : 0) + 1.0);

            double cohortWeight = 1.0d - personalWeight;
            double axisScore = activity.getTargetAxis().equals(selectedAxis) ? 0.3d * cohortWeight : 0.0d;
            double cohortScore = cohortAvgScores.getOrDefault(activityId, 0.0d) * cohortWeight;
            double preferenceScore = calculatePreferenceScore(activity, recentRated) * personalWeight;
            double similarityScore = calculateSimilarityScore(activity, currentSignals, recentDiaries, recommendationBySession, sessionId) * personalWeight;
            double contextScore = calculateContextScore(activity, currentSignals);
            double onboardingScore = interestAxisWeights.getOrDefault(activity.getTargetAxis(), 0.0d) * 0.2d * cohortWeight;
            double banditScore = sampleBeta(alpha, beta) * 0.35d;
            double diversityPenalty = 0.0d;
            if (recentActivityIds.contains(activityId)) {
                diversityPenalty = -0.30d;
            } else if (recentCategories.contains(activity.getCategory())) {
                diversityPenalty = -0.15d;
            }
            double totalScore = axisScore + cohortScore + onboardingScore + preferenceScore + similarityScore + contextScore + banditScore + diversityPenalty;

            scoredCandidates.add(new CandidateScore(
                    activity,
                    totalScore,
                    axisScore,
                    preferenceScore,
                    similarityScore,
                    contextScore,
                    banditScore
            ));
        }

        scoredCandidates.sort(Comparator.comparingDouble(CandidateScore::totalScore).reversed());
        if (!scoredCandidates.isEmpty()) {
            CandidateScore winner = scoredCandidates.get(0);
            List<Integer> rankedIds = scoredCandidates.stream()
                    .map(candidate -> candidate.activity().getActivityId())
                    .toList();
            return new ScoredSelection(winner.activity(), rankedIds, scoredCandidates);
        }

        ActivityCatalog fallback = activityCatalogPort.findByTargetAxis(selectedAxis).stream()
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR));
        CandidateScore fallbackScore = new CandidateScore(fallback, 1.0d, 1.0d, 0.0d, 0.0d, 0.0d, 0.0d);
        return new ScoredSelection(fallback, List.of(fallback.getActivityId()), List.of(fallbackScore));
    }

    private BanditStat createInitialBanditStat(String selectedAxis, Integer activityId) {
        BanditStat stat = new BanditStat();
        stat.setSelectedAxis(selectedAxis);
        stat.setActivityId(activityId);
        stat.setSuccessCount(0);
        stat.setFailureCount(0);
        stat.setAlpha(1.0);
        stat.setBeta(1.0);
        stat.setUpdatedAt(OffsetDateTime.now(KST));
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

    private String buildReasonText(String sourceType, String selectedAxis, ScoredSelection selection) {
        ActivityCatalog activity = selection.activity();
        CandidateScore top = selection.candidates().isEmpty() ? null : selection.candidates().get(0);
        if (top == null) {
            return activity.getTitle() + "을(를) 추천합니다.";
        }

        String title = activity.getTitle();
        double maxComponent = 0.0d;
        String dominant = "axis";

        if (top.similarityScore() > maxComponent) { maxComponent = top.similarityScore(); dominant = "similarity"; }
        if (top.preferenceScore() > maxComponent) { maxComponent = top.preferenceScore(); dominant = "preference"; }
        if (top.contextScore() > maxComponent) { maxComponent = top.contextScore(); dominant = "context"; }
        if (top.banditScore() > maxComponent) { maxComponent = top.banditScore(); dominant = "bandit"; }

        return switch (dominant) {
            case "similarity" -> "과거 비슷한 날의 반응을 참고해 " + title + "을(를) 추천합니다.";
            case "preference" -> "최근 선호 패턴을 반영해 " + title + "을(를) 추천합니다.";
            case "context" -> "오늘의 상태와 일정을 고려해 " + title + "을(를) 추천합니다.";
            case "bandit" -> "새로운 활동을 탐색해보세요! " + title + "은(는) 어떨까요?";
            default -> "오늘 부족한 " + selectedAxis + " 축을 보완하기 위해 " + title + "을(를) 추천합니다.";
        };
    }

    private Map<String, Double> buildInterestAxisWeights(UUID userId) {
        List<UserInterest> interests = userInterestPort.findByUserId(userId);
        if (interests.isEmpty()) {
            return Map.of();
        }
        List<String> codeIds = interests.stream().map(UserInterest::getCodeId).toList();
        List<InterestAxisMapping> mappings = interestAxisMappingPort.findByCodeIds(codeIds);
        Map<String, Double> axisWeights = new HashMap<>();
        for (InterestAxisMapping mapping : mappings) {
            axisWeights.merge(mapping.getTargetAxis(), mapping.getWeight(), Double::sum);
        }
        // 정규화: 최대값을 1.0으로
        double max = axisWeights.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (max > 0) {
            axisWeights.replaceAll((axis, weight) -> weight / max);
        }
        return axisWeights;
    }

    private Map<Integer, Double> buildCohortAvgScores(String selectedAxis) {
        List<Recommendation> ratedByAxis = recommendationPort.findRatedByAxis(selectedAxis);
        Map<Integer, List<Integer>> scoresByActivity = new HashMap<>();
        for (Recommendation rec : ratedByAxis) {
            scoresByActivity.computeIfAbsent(rec.getActivityId(), k -> new ArrayList<>())
                    .add(rec.getFeedbackScore());
        }
        Map<Integer, Double> avgScores = new HashMap<>();
        for (var entry : scoresByActivity.entrySet()) {
            double avg = entry.getValue().stream().mapToInt(Integer::intValue).average().orElse(5.0);
            avgScores.put(entry.getKey(), (avg - 5.0) / 5.0);
        }
        return avgScores;
    }

    private LocalDate currentBusinessDate() {
        OffsetDateTime now = OffsetDateTime.now(KST);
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

    private double calculatePreferenceScore(ActivityCatalog candidate, List<Recommendation> recentRated) {
        if (recentRated.isEmpty()) {
            return 0.0d;
        }

        double total = 0.0d;
        int matched = 0;
        for (Recommendation recommendation : recentRated) {
            ActivityCatalog pastActivity = activityCatalogPort.findById(recommendation.getActivityId()).orElse(null);
            if (pastActivity == null) {
                continue;
            }

            double normalized = normalizeFeedbackScore(recommendation.getFeedbackScore());
            double score = 0.0d;
            if (candidate.getActivityId().equals(pastActivity.getActivityId())) {
                score += 0.35d;
            }
            if (safeEquals(candidate.getCategory(), pastActivity.getCategory())) {
                score += 0.20d;
            }
            if (safeEquals(candidate.getPlaceType(), pastActivity.getPlaceType())) {
                score += 0.10d;
            }
            if (safeEquals(candidate.getSocialType(), pastActivity.getSocialType())) {
                score += 0.10d;
            }
            if (safeEquals(candidate.getIntensity(), pastActivity.getIntensity())) {
                score += 0.10d;
            }
            if (candidate.getDurationMin() != null && pastActivity.getDurationMin() != null
                    && Math.abs(candidate.getDurationMin() - pastActivity.getDurationMin()) <= 10) {
                score += 0.10d;
            }

            if (score > 0) {
                total += score * normalized;
                matched++;
            }
        }

        return matched == 0 ? 0.0d : total / matched;
    }

    private double calculateSimilarityScore(
            ActivityCatalog candidate,
            ContextSignals currentSignals,
            List<Diary> recentDiaries,
            Map<UUID, Recommendation> recommendationBySession,
            UUID currentSessionId
    ) {
        double best = 0.0d;

        for (Diary diary : recentDiaries) {
            if (diary.getSessionId().equals(currentSessionId)) {
                continue;
            }

            Recommendation pastRecommendation = recommendationBySession.get(diary.getSessionId());
            if (pastRecommendation == null || pastRecommendation.getFeedbackScore() == null) {
                continue;
            }

            DailyInsight pastInsight = dailyInsightPort.findBySessionId(diary.getSessionId()).orElse(null);
            if (pastInsight == null) {
                continue;
            }

            ContextSignals pastSignals = buildContextSignals(
                    diary,
                    pastInsight,
                    List.of(),
                    normalizeAxisCode(pastInsight.getSelectedAxis())
            );

            double axisSimilarity = currentSignals.selectedAxis().equals(pastSignals.selectedAxis()) ? 0.35d : 0.0d;
            double keywordSimilarity = overlapScore(currentSignals.keywords(), pastSignals.keywords()) * 0.40d;
            double emotionSimilarity = vectorSimilarity(currentSignals.ekman(), pastSignals.ekman()) * 0.25d;
            double similarity = axisSimilarity + keywordSimilarity + emotionSimilarity;
            if (similarity <= 0.0d) {
                continue;
            }

            ActivityCatalog pastActivity = activityCatalogPort.findById(pastRecommendation.getActivityId()).orElse(null);
            if (pastActivity == null) {
                continue;
            }

            double candidateMatch = 0.0d;
            if (candidate.getActivityId().equals(pastActivity.getActivityId())) {
                candidateMatch = 0.60d;
            } else if (safeEquals(candidate.getCategory(), pastActivity.getCategory())) {
                candidateMatch = 0.35d;
            } else if (safeEquals(candidate.getIntensity(), pastActivity.getIntensity())) {
                candidateMatch = 0.20d;
            }

            double reward = Math.max(0.0d, normalizeFeedbackScore(pastRecommendation.getFeedbackScore()));
            best = Math.max(best, similarity * candidateMatch * reward);
        }

        return best;
    }

    private double calculateContextScore(ActivityCatalog candidate, ContextSignals signals) {
        double score = 0.0d;

        if (signals.hasSchedule()) {
            if (candidate.getDurationMin() != null && candidate.getDurationMin() <= 15) {
                score += 0.20d;
            }
            if ("low".equals(candidate.getIntensity())) {
                score += 0.10d;
            }
        }

        if (signals.hasStressKeyword()) {
            if ("low".equals(candidate.getIntensity())) {
                score += 0.15d;
            }
            if ("solo".equals(candidate.getSocialType())) {
                score += 0.10d;
            }
            if ("mindful".equals(candidate.getCategory()) || "emotional".equals(candidate.getCategory())) {
                score += 0.10d;
            }
        }

        if (signals.hasSocialKeyword()) {
            if ("group".equals(candidate.getSocialType())) {
                score += 0.15d;
            }
            if ("social".equals(candidate.getCategory())) {
                score += 0.10d;
            }
        }

        if (signals.hasEnergyKeyword()) {
            if ("physical".equals(candidate.getCategory())) {
                score += 0.15d;
            }
            if ("medium".equals(candidate.getIntensity())) {
                score += 0.05d;
            }
        }

        if (signals.hasAchievementKeyword()) {
            if ("growth".equals(candidate.getCategory()) || "work".equals(candidate.getCategory())) {
                score += 0.15d;
            }
            if ("medium".equals(candidate.getIntensity()) || "high".equals(candidate.getIntensity())) {
                score += 0.05d;
            }
        }

        if (signals.hasRestKeyword()) {
            if ("mindful".equals(candidate.getCategory()) || "emotional".equals(candidate.getCategory())) {
                score += 0.15d;
            }
            if ("low".equals(candidate.getIntensity())) {
                score += 0.10d;
            }
            if ("solo".equals(candidate.getSocialType())) {
                score += 0.05d;
            }
        }

        return score;
    }

    private ContextSignals buildContextSignals(
            Diary diary,
            DailyInsight insight,
            List<TodoItem> todos,
            String selectedAxis
    ) {
        Set<String> keywords = new HashSet<>();
        if (diary != null) {
            keywords.addAll(parseJsonList(diary.getTagsJson()));
            keywords.addAll(parseJsonList(diary.getHighlightsJson()));
            keywords.addAll(parseJsonList(diary.getChallengesJson()));
            keywords.addAll(tokenize(diary.getTitle()));
            keywords.addAll(tokenize(diary.getBody()));
        }

        boolean hasSchedule = todos.stream().anyMatch(todo ->
                todo.getContent() != null && !todo.getContent().isBlank()
        );
        boolean hasStressKeyword = containsAny(keywords, Set.of("피곤", "지침", "스트레스", "불안", "걱정", "압박", "긴장"));
        boolean hasSocialKeyword = containsAny(keywords, Set.of("사람", "친구", "가족", "동료", "관계", "외로움", "만남", "대화", "팀"));
        boolean hasEnergyKeyword = containsAny(keywords, Set.of("운동", "산책", "걷기", "활동", "리프레시", "기운"));
        boolean hasAchievementKeyword = containsAny(keywords, Set.of("성과", "목표", "달성", "완료", "해냈", "성공", "뿌듯"));
        boolean hasRestKeyword = containsAny(keywords, Set.of("쉬고", "편안", "여유", "느긋", "휴식", "릴랙스", "충전"));

        return new ContextSignals(
                keywords,
                parseJsonMap(insight.getEkmanEmotionsJson()),
                selectedAxis,
                hasSchedule,
                hasStressKeyword,
                hasSocialKeyword,
                hasEnergyKeyword,
                hasAchievementKeyword,
                hasRestKeyword
        );
    }

    private void saveImpressions(
            Recommendation recommendation,
            UUID sessionId,
            String selectedAxis,
            String sourceType,
            List<CandidateScore> candidates
    ) {
        if (candidates.isEmpty()) {
            return;
        }

        List<RecommendationImpression> impressions = new ArrayList<>();
        int rank = 1;
        for (CandidateScore candidate : candidates) {
            RecommendationImpression impression = new RecommendationImpression();
            impression.setUserId(recommendation.getUserId());
            impression.setSessionId(sessionId);
            impression.setRecId(recommendation.getRecId());
            impression.setActivityId(candidate.activity().getActivityId());
            impression.setSelectedAxis(selectedAxis);
            impression.setSourceType(sourceType);
            impression.setRankOrder(rank++);
            impression.setScoreTotal(candidate.totalScore());
            impression.setScoreAxis(candidate.axisScore());
            impression.setScorePreference(candidate.preferenceScore());
            impression.setScoreSimilarity(candidate.similarityScore());
            impression.setScoreContext(candidate.contextScore());
            impression.setScoreBandit(candidate.banditScore());
            impression.setShownAt(OffsetDateTime.now(KST));
            impressions.add(impression);
        }
        recommendationImpressionPort.saveAll(impressions);
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse json list: {}", e.getMessage());
            return List.of();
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

    private List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String[] rawTokens = TOKEN_SPLIT.split(text.toLowerCase());
        List<String> tokens = new ArrayList<>();
        for (String token : rawTokens) {
            if (token.length() >= 2) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    private boolean safeEquals(String left, String right) {
        return left != null && left.equals(right);
    }

    private double normalizeFeedbackScore(Integer score) {
        if (score == null) {
            return 0.0d;
        }
        return (score - 5.0d) / 5.0d;
    }

    private boolean containsAny(Set<String> keywords, Set<String> probes) {
        for (String probe : probes) {
            if (keywords.stream().anyMatch(keyword -> keyword.contains(probe) || probe.contains(keyword))) {
                return true;
            }
        }
        return false;
    }

    private double overlapScore(Set<String> left, Set<String> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0d;
        }
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        return union.isEmpty() ? 0.0d : (double) intersection.size() / union.size();
    }

    private double vectorSimilarity(Map<String, Double> left, Map<String, Double> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0d;
        }
        double diff = 0.0d;
        Set<String> keys = new HashSet<>(left.keySet());
        keys.addAll(right.keySet());
        for (String key : keys) {
            diff += Math.abs(left.getOrDefault(key, 0.0d) - right.getOrDefault(key, 0.0d));
        }
        return Math.max(0.0d, 1.0d - (diff / Math.max(1, keys.size())));
    }

    private record CandidateScore(
            ActivityCatalog activity,
            double totalScore,
            double axisScore,
            double preferenceScore,
            double similarityScore,
            double contextScore,
            double banditScore
    ) {
    }

    private record ScoredSelection(
            ActivityCatalog activity,
            List<Integer> rankedCandidateIds,
            List<CandidateScore> candidates
    ) {
    }

    private record ContextSignals(
            Set<String> keywords,
            Map<String, Double> ekman,
            String selectedAxis,
            boolean hasSchedule,
            boolean hasStressKeyword,
            boolean hasSocialKeyword,
            boolean hasEnergyKeyword,
            boolean hasAchievementKeyword,
            boolean hasRestKeyword
    ) {
    }

    private record AgeBand(
            LocalDate from,
            LocalDate to
    ) {
        private static AgeBand fromBirthDate(LocalDate birthDate) {
            LocalDate today = LocalDate.now(KST);
            if (birthDate == null) {
                return new AgeBand(LocalDate.of(1900, 1, 1), today);
            }

            int age = Period.between(birthDate, today).getYears();
            if (age < 20) {
                return new AgeBand(today.minusYears(19), today);
            }

            int decadeFloor = Math.min((age / 10) * 10, 50);
            LocalDate youngest = today.minusYears(decadeFloor);
            LocalDate oldest = decadeFloor >= 50
                    ? LocalDate.of(1900, 1, 1)
                    : today.minusYears(decadeFloor + 9L);
            return new AgeBand(oldest, youngest);
        }
    }
}
