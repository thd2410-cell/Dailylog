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
import com.dailylog.api.domains.recommendation.application.port.out.DiaryEmbeddingPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationFeedbackPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationCandidateLinkPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationImpressionPort;
import com.dailylog.api.domains.recommendation.application.port.out.InterestAxisMappingPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.application.port.out.UserActionCandidatePort;
import com.dailylog.api.domains.auth.application.port.out.UserInterestPort;
import com.dailylog.api.domains.auth.domain.model.UserInterest;
import com.dailylog.api.domains.recommendation.domain.model.InterestAxisMapping;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.BanditStat;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationFeedback;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationCandidateLink;
import com.dailylog.api.domains.recommendation.domain.model.RecommendationImpression;
import com.dailylog.api.domains.recommendation.domain.model.SimilarDiaryMatch;
import com.dailylog.api.domains.recommendation.domain.model.UserActionCandidate;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.external.ai.AiServerClient;
import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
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
    private static final int SIMILAR_DIARY_LIMIT = 5;
    private static final int TAG_EXPANSION_WINDOW_DAYS = 90;
    private static final int TAG_EXPANSION_LIMIT = 4;
    private static final int CANDIDATE_FEEDBACK_LIMIT = 10;
    private static final int CANDIDATE_PROMOTION_SCORE_THRESHOLD = 2;
    private static final double HAPPINESS_TAG_THRESHOLD = 0.5d;
    private static final double PERSONAL_WEIGHT_MIN = 0.2d;
    private static final double PERSONAL_WEIGHT_MAX = 0.8d;
    private static final Pattern TOKEN_SPLIT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\p{IsIdeographic}]+");

    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final BanditStatPort banditStatPort;
    private final DailyInsightPort dailyInsightPort;
    private final DiaryEmbeddingPort diaryEmbeddingPort;
    private final ConversationSessionPort sessionPort;
    private final DiaryPort diaryPort;
    private final TodoItemPort todoItemPort;
    private final RecommendationFeedbackPort recommendationFeedbackPort;
    private final RecommendationCandidateLinkPort recommendationCandidateLinkPort;
    private final RecommendationImpressionPort recommendationImpressionPort;
    private final InterestAxisMappingPort interestAxisMappingPort;
    private final UserInterestPort userInterestPort;
    private final LoadUserPort loadUserPort;
    private final UserActionCandidatePort userActionCandidatePort;
    private final AiServerClient aiServerClient;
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
        Recommendation recommendation = recommendationPort.findLatestUnratedByUserId(userId).orElse(null);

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

        Recommendation recommendation = recommendationPort.findById(request.getRecId())
                .orElseThrow(() -> new BusinessException(ErrorCode.REC_NOT_FOUND));

        if (!userId.equals(recommendation.getUserId())) {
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

        // 암묵적 피드백: 투두 완료/거절/무시 상태 반영
        TodoItem todo = todoItemPort.findByRecommendedRecId(recommendation.getRecId()).orElse(null);
        if (todo != null) {
            double implicitBeta = resolveImplicitFeedback(todo);
            if (implicitBeta > 0) {
                stat.setFailureCount(stat.getFailureCount() + (int) Math.ceil(implicitBeta));
            } else if (Boolean.TRUE.equals(todo.getIsCompleted())) {
                stat.setSuccessCount(stat.getSuccessCount() + 1);
            }
        }

        stat.setAlpha(stat.getSuccessCount() + 1.0);
        stat.setBeta(stat.getFailureCount() + 1.0);
        stat.setUpdatedAt(OffsetDateTime.now(KST));

        if (stat.getStatId() == null) {
            banditStatPort.save(stat);
        } else {
            banditStatPort.update(stat);
        }

        updateCandidateFeedback(userId, recommendation);
    }

    @Override
    @Transactional
    public void measurePreviousEffect(UUID userId) {
        LocalDate today = LocalDate.now(KST);
        LocalDate yesterday = today.minusDays(1);

        Recommendation prevRec = recommendationPort.findByUserIdAndSessionDate(userId, yesterday).orElse(null);
        if (prevRec == null || prevRec.getEffectScore() != null) {
            return;
        }

        DailyInsight yesterdayInsight = dailyInsightPort.findByUserIdWithDateRange(userId, yesterday, yesterday)
                .stream().findFirst().orElse(null);
        DailyInsight todayInsight = dailyInsightPort.findByUserIdWithDateRange(userId, today, today)
                .stream().findFirst().orElse(null);

        if (yesterdayInsight == null || todayInsight == null) {
            return;
        }

        Map<String, Double> yesterdayScores = parseJsonMap(
                yesterdayInsight.getSixStateScoresJson() != null
                        ? yesterdayInsight.getSixStateScoresJson()
                        : yesterdayInsight.getWellnessScoresJson());
        Map<String, Double> todayScores = parseJsonMap(
                todayInsight.getSixStateScoresJson() != null
                        ? todayInsight.getSixStateScoresJson()
                        : todayInsight.getWellnessScoresJson());

        if (yesterdayScores.isEmpty() || todayScores.isEmpty()) {
            return;
        }

        String targetAxis = prevRec.getSelectedAxis();
        double yesterdayVal = yesterdayScores.getOrDefault(targetAxis, 0.5);
        double todayVal = todayScores.getOrDefault(targetAxis, 0.5);
        double effect = todayVal - yesterdayVal;

        prevRec.setEffectScore(Math.round(effect * 1000.0) / 1000.0);
        recommendationPort.update(prevRec);

        if (effect > 0) {
            BanditStat stat = banditStatPort.findBySelectedAxisAndActivityId(
                    prevRec.getSelectedAxis(), prevRec.getActivityId()
            ).orElse(null);
            if (stat != null) {
                stat.setSuccessCount(stat.getSuccessCount() + 1);
                stat.setAlpha(stat.getSuccessCount() + 1.0);
                stat.setUpdatedAt(OffsetDateTime.now(KST));
                banditStatPort.update(stat);
            }
        }

        log.info("활동 효과 측정: userId={}, axis={}, effect={}, activityId={}",
                userId, targetAxis, effect, prevRec.getActivityId());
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
        List<Integer> candidateIds = recallCandidateIds(userId, sessionId, selectedAxis);
        Map<String, String> wellnessTrend = buildWellnessTrend(userId, sixStateScores);
        ScoredSelection selection = pickFinalActivity(
                userId,
                sessionId,
                selectedAxis,
                personalWeight,
                candidateIds,
                insight,
                diary,
                currentTodos,
                wellnessTrend
        );

        Recommendation recommendation = new Recommendation();
        recommendation.setUserId(userId);
        recommendation.setSessionId(session.getSessionId());
        recommendation.setSelectedAxis(selectedAxis);
        recommendation.setSourceType(sourceType);
        recommendation.setCandidateIdsJson(toJson(selection.rankedCandidateIds()));
        recommendation.setActivityId(selection.activity().getActivityId());
        recommendation.setReasonText(buildRecommendationReason(sourceType, selectedAxis, selection));

        // AI 추천 메시지 생성 (활동 확정 후 호출)
        try {
            Map<String, Double> ekmanEmotions = insight.getEkmanEmotionsJson() != null
                    ? parseJsonMap(insight.getEkmanEmotionsJson())
                    : Map.of();

            AiRequest.RecommendationMessage msgRequest = AiRequest.RecommendationMessage.builder()
                    .userKey(userId.toString())
                    .wellnessScores(sixStateScores)
                    .ekmanEmotions(ekmanEmotions)
                    .selectedAxis(selectedAxis)
                    .activityTitle(selection.activity().getTitle())
                    .activityDescription(selection.activity().getDescription())
                    .build();

            AiResponse.RecommendationMessage msgResponse = aiServerClient.getRecommendationMessage(msgRequest);
            if (msgResponse != null && msgResponse.getRecommendationMessage() != null) {
                recommendation.setRecommendationMessage(msgResponse.getRecommendationMessage());
            }
        } catch (Exception e) {
            log.warn("AI 추천 메시지 생성 실패, 기본 reasonText 사용: {}", e.getMessage());
        }

        recommendationPort.save(recommendation);

        saveCandidateLinks(recommendation, userId, selectedAxis, selection.activity());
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
        if (insight.getSelectedAxis() != null && !insight.getSelectedAxis().isBlank()) {
            return normalizeAxisCode(insight.getSelectedAxis());
        }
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

    private List<Integer> recallCandidateIds(UUID userId, UUID currentSessionId, String selectedAxis) {
        LinkedHashSet<Integer> candidateIds = new LinkedHashSet<>();

        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        AgeBand ageBand = AgeBand.fromBirthDate(user.getBirthDate());
        List<Integer> recalled = recommendationPort.findTopActivityIdsBySegmentAndAxis(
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
        candidateIds.addAll(recalled);
        candidateIds.addAll(userActionCandidatePort.findTopPromotedActivityIdsByUserAndAxis(
                userId,
                selectedAxis,
                TAG_EXPANSION_LIMIT
        ));
        candidateIds.addAll(buildStoredCandidateMappedActivityIds(userId, selectedAxis));
        candidateIds.addAll(buildTagExpansionCandidateIds(userId, currentSessionId, selectedAxis));

        for (ActivityCatalog activity : activityCatalogPort.findByTargetAxis(selectedAxis)) {
            if (candidateIds.size() >= CANDIDATE_LIMIT) {
                break;
            }
            candidateIds.add(activity.getActivityId());
        }

        return new ArrayList<>(candidateIds);
    }

    private List<Integer> buildTagExpansionCandidateIds(UUID userId, UUID currentSessionId, String selectedAxis) {
        LocalDate to = currentBusinessDate();
        LocalDate from = to.minusDays(TAG_EXPANSION_WINDOW_DAYS);

        List<ActivityCatalog> axisActivities = activityCatalogPort.findByTargetAxis(selectedAxis);
        if (axisActivities.isEmpty()) {
            return List.of();
        }

        Map<UUID, DailyInsight> insightBySessionId = new HashMap<>();
        for (DailyInsight insight : dailyInsightPort.findByUserIdWithDateRange(userId, from, to)) {
            insightBySessionId.put(insight.getSessionId(), insight);
        }

        LinkedHashSet<Integer> expanded = new LinkedHashSet<>();
        for (Diary diary : diaryPort.findRecentByUserId(userId, RECENT_HISTORY_LIMIT)) {
            if (diary.getSessionId() == null || diary.getSessionId().equals(currentSessionId)) {
                continue;
            }

            DailyInsight insight = insightBySessionId.get(diary.getSessionId());
            if (!isPositiveTagSource(userId, diary.getSessionId(), insight)) {
                continue;
            }

            for (String tag : parseJsonList(diary.getTagsJson())) {
                String normalizedTag = normalizeTag(tag);
                if (normalizedTag == null) {
                    continue;
                }

                ActivityCatalog matched = findBestTagMatchedActivity(axisActivities, normalizedTag);
                if (matched == null) {
                    continue;
                }

                expanded.add(matched.getActivityId());
                if (expanded.size() >= TAG_EXPANSION_LIMIT) {
                    return new ArrayList<>(expanded);
                }
            }
        }

        return new ArrayList<>(expanded);
    }

    private List<Integer> buildStoredCandidateMappedActivityIds(UUID userId, String selectedAxis) {
        List<ActivityCatalog> axisActivities = activityCatalogPort.findByTargetAxis(selectedAxis);
        if (axisActivities.isEmpty()) {
            return List.of();
        }

        LinkedHashSet<Integer> mapped = new LinkedHashSet<>();
        for (var candidate : userActionCandidatePort.findByUserIdAndAxis(userId, selectedAxis, CANDIDATE_FEEDBACK_LIMIT)) {
            if (candidate.getPromotedActivityId() != null) {
                mapped.add(candidate.getPromotedActivityId());
                continue;
            }

            ActivityCatalog matched = findBestStoredCandidateActivity(axisActivities, candidate.getNormalizedAction());
            if (matched != null) {
                mapped.add(matched.getActivityId());
            }
            if (mapped.size() >= TAG_EXPANSION_LIMIT) {
                break;
            }
        }
        return new ArrayList<>(mapped);
    }

    private void saveCandidateLinks(Recommendation recommendation, UUID userId, String selectedAxis, ActivityCatalog selectedActivity) {
        List<RecommendationCandidateLink> links = new ArrayList<>();
        for (UserActionCandidate candidate : userActionCandidatePort.findByUserIdAndAxis(userId, selectedAxis, CANDIDATE_FEEDBACK_LIMIT)) {
            boolean linked = false;
            if (candidate.getPromotedActivityId() != null && candidate.getPromotedActivityId().equals(selectedActivity.getActivityId())) {
                linked = true;
            } else if (calculateTagMatchScore(selectedActivity, candidate.getNormalizedAction()) >= 0.6d) {
                linked = true;
            }

            if (!linked) {
                continue;
            }

            RecommendationCandidateLink link = new RecommendationCandidateLink();
            link.setRecommendationId(recommendation.getRecId());
            link.setCandidateId(candidate.getCandidateId());
            link.setActivityId(selectedActivity.getActivityId());
            links.add(link);
        }

        if (!links.isEmpty()) {
            recommendationCandidateLinkPort.saveAll(links);
        }
    }

    private boolean isPositiveTagSource(UUID userId, UUID sessionId, DailyInsight insight) {
        double happiness = insight != null
                ? parseJsonMap(insight.getEkmanEmotionsJson()).getOrDefault("happiness", 0.0d)
                : 0.0d;
        if (happiness >= HAPPINESS_TAG_THRESHOLD) {
            return true;
        }

        return recommendationPort.findByUserIdAndSessionId(userId, sessionId).stream()
                .map(Recommendation::getFeedbackScore)
                .filter(score -> score != null)
                .anyMatch(score -> score >= SUCCESS_SCORE_THRESHOLD);
    }

    private ActivityCatalog findBestTagMatchedActivity(List<ActivityCatalog> activities, String normalizedTag) {
        ActivityCatalog best = null;
        double bestScore = 0.0d;

        for (ActivityCatalog activity : activities) {
            double score = calculateTagMatchScore(activity, normalizedTag);
            if (score > bestScore) {
                bestScore = score;
                best = activity;
            }
        }

        return bestScore >= 0.75d ? best : null;
    }

    private ActivityCatalog findBestStoredCandidateActivity(List<ActivityCatalog> activities, String normalizedAction) {
        ActivityCatalog best = null;
        double bestScore = 0.0d;

        for (ActivityCatalog activity : activities) {
            double score = calculateTagMatchScore(activity, normalizedAction);
            if (score > bestScore) {
                bestScore = score;
                best = activity;
            }
        }

        return bestScore >= 0.6d ? best : null;
    }

    private double calculateTagMatchScore(ActivityCatalog activity, String normalizedTag) {
        String title = normalizeCompact(activity.getTitle());
        String description = normalizeCompact(activity.getDescription());
        double canonicalScore = calculateCanonicalCandidateScore(title, description, normalizedTag);
        if (canonicalScore > 0.0d) {
            return canonicalScore;
        }

        if (title.contains(normalizedTag) || normalizedTag.contains(title)) {
            return 1.0d;
        }
        if (description.contains(normalizedTag)) {
            return 0.85d;
        }

        double best = 0.0d;
        for (String token : tokenize(activity.getTitle())) {
            String normalizedToken = normalizeCompact(token);
            if (normalizedToken.length() < 2) {
                continue;
            }
            if (normalizedToken.contains(normalizedTag) || normalizedTag.contains(normalizedToken)) {
                best = Math.max(best, 0.8d);
            }
        }
        for (String token : tokenize(activity.getDescription())) {
            String normalizedToken = normalizeCompact(token);
            if (normalizedToken.length() < 2) {
                continue;
            }
            if (normalizedToken.contains(normalizedTag) || normalizedTag.contains(normalizedToken)) {
                best = Math.max(best, 0.75d);
            }
        }
        return best;
    }

    private double calculateCanonicalCandidateScore(String title, String description, String normalizedTag) {
        if (normalizedTag == null || normalizedTag.isBlank()) {
            return 0.0d;
        }

        if (safeEquals(normalizedTag, "journaling")
                && (title.contains("일기") || title.contains("메모") || description.contains("기록"))) {
            return 0.95d;
        }
        if (containsAnyNormalized(normalizedTag,
                "selfreflection", "emotionalprocessing", "emotionalawareness",
                "practiceselfexpression", "practiceselfawareness", "processemotions")
                && (title.contains("일기") || title.contains("회고") || title.contains("메모") || description.contains("감정"))) {
            return 0.9d;
        }
        if (containsAnyNormalized(normalizedTag, "familybonding", "maintainfamilyconnections", "socialconnection")
                && (title.contains("가족") || title.contains("친구") || title.contains("대화") || title.contains("감사"))) {
            return 0.95d;
        }
        if (containsAnyNormalized(normalizedTag, "mindfulappreciation")
                && (title.contains("감사") || title.contains("식사") || description.contains("마음"))) {
            return 0.95d;
        }
        if (containsAnyNormalized(normalizedTag, "creatingcalmspaces", "selfreflection")
                && (title.contains("감사") || title.contains("대화") || title.contains("가족") || description.contains("마음"))) {
            return 0.85d;
        }
        if (containsAnyNormalized(normalizedTag, "timemanagement")
                && (title.contains("식사") || title.contains("가족") || description.contains("한 끼"))) {
            return 0.8d;
        }
        if (safeEquals(normalizedTag, "mindfulappreciation")
                && (title.contains("감사") || title.contains("명상") || title.contains("자연"))) {
            return 0.95d;
        }
        if (containsAnyNormalized(normalizedTag, "restrecovery", "selfcare", "maintainroutines", "stayhydrated")
                && (title.contains("차") || title.contains("음악") || title.contains("명상") || title.contains("워라밸"))) {
            return 0.85d;
        }
        return 0.0d;
    }

    private boolean containsAnyNormalized(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private ScoredSelection pickFinalActivity(
            UUID userId,
            UUID sessionId,
            String selectedAxis,
            double personalWeight,
            List<Integer> candidateIds,
            DailyInsight currentInsight,
            Diary currentDiary,
            List<TodoItem> currentTodos,
            Map<String, String> wellnessTrend
    ) {
        Map<Integer, BanditStat> statMap = new HashMap<>();
        for (BanditStat stat : banditStatPort.findBySelectedAxis(selectedAxis)) {
            statMap.put(stat.getActivityId(), stat);
        }

        ContextSignals currentSignals = buildContextSignals(currentDiary, currentInsight, currentTodos, selectedAxis);
        Map<Integer, Double> similarSituationScores = buildSimilarSituationScores(userId, currentDiary);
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
            if (!safeEquals(activity.getTargetAxis(), selectedAxis)) {
                continue;
            }

            BanditStat stat = statMap.get(activityId);
            double alpha = stat != null && stat.getAlpha() != null ? stat.getAlpha() : ((stat != null ? stat.getSuccessCount() : 0) + 1.0);
            double beta = stat != null && stat.getBeta() != null ? stat.getBeta() : ((stat != null ? stat.getFailureCount() : 0) + 1.0);

            double cohortWeight = 1.0d - personalWeight;
            double axisScore = activity.getTargetAxis().equals(selectedAxis) ? 0.3d * cohortWeight : 0.0d;
            double cohortScore = cohortAvgScores.getOrDefault(activityId, 0.0d) * cohortWeight;
            double contextScore = calculateContextScore(activity, currentSignals);
            double onboardingScore = interestAxisWeights.getOrDefault(activity.getTargetAxis(), 0.0d) * 0.2d * cohortWeight;
            double similarSituationScore = similarSituationScores.getOrDefault(activityId, 0.0d) * personalWeight;
            double banditScore = sampleBeta(alpha, beta) * 0.35d;
            double diversityPenalty = 0.0d;
            if (recentActivityIds.contains(activityId)) {
                diversityPenalty = -0.30d;
            } else if (recentCategories.contains(activity.getCategory())) {
                diversityPenalty = -0.15d;
            }
            double trendBonus = calculateTrendBonus(activity.getTargetAxis(), wellnessTrend);
            double totalScore = (axisScore + cohortScore + onboardingScore + contextScore + similarSituationScore + banditScore + diversityPenalty) * trendBonus;

            scoredCandidates.add(new CandidateScore(
                    activity,
                    totalScore,
                    axisScore,
                    similarSituationScore,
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
        CandidateScore fallbackScore = new CandidateScore(fallback, 1.0d, 1.0d, 0.0d, 0.0d, 0.0d);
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
                .recommendationMessage(recommendation.getRecommendationMessage())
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

        if (top.contextScore() > maxComponent) { maxComponent = top.contextScore(); dominant = "context"; }
        if (top.banditScore() > maxComponent) { dominant = "bandit"; }

        return switch (dominant) {
            case "context" -> "오늘의 상태와 일정을 고려해 " + title + "을(를) 추천합니다.";
            case "bandit" -> "새로운 활동을 탐색해보세요! " + title + "은(는) 어떨까요?";
            default -> "오늘 부족한 " + selectedAxis + " 축을 보완하기 위해 " + title + "을(를) 추천합니다.";
        };
    }

    private String buildRecommendationReason(String sourceType, String selectedAxis, ScoredSelection selection) {
        ActivityCatalog activity = selection.activity();
        CandidateScore top = selection.candidates().isEmpty() ? null : selection.candidates().get(0);
        if (top == null) {
            return activity.getTitle() + "을(를) 추천합니다.";
        }

        String title = activity.getTitle();
        double maxComponent = 0.0d;
        String dominant = "axis";

        if (top.similarSituationScore() > maxComponent) {
            maxComponent = top.similarSituationScore();
            dominant = "similar";
        }
        if (top.contextScore() > maxComponent) {
            maxComponent = top.contextScore();
            dominant = "context";
        }
        if (top.banditScore() > maxComponent) {
            dominant = "bandit";
        }

        return switch (dominant) {
            case "similar" -> "비슷한 상태였던 이전 기록에서 반응이 좋았던 활동이라 " + title + "을(를) 추천합니다.";
            case "context" -> "오늘의 상태와 일정 부담을 고려해 " + title + "을(를) 추천합니다.";
            case "bandit" -> "새로운 반응을 탐색하기 위해 " + title + "을(를) 추천합니다.";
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

    private Map<Integer, Double> buildSimilarSituationScores(UUID userId, Diary currentDiary) {
        if (currentDiary == null || currentDiary.getDiaryId() == null) {
            return Map.of();
        }

        Optional<DiaryEmbedding> currentEmbeddingOpt = diaryEmbeddingPort.findByDiaryId(currentDiary.getDiaryId());
        if (currentEmbeddingOpt.isEmpty() || currentEmbeddingOpt.get().getEmbeddingLiteral() == null) {
            return Map.of();
        }

        List<SimilarDiaryMatch> similarDiaries = diaryEmbeddingPort.findSimilarByUserId(
                userId,
                currentDiary.getDiaryId(),
                currentEmbeddingOpt.get().getEmbeddingLiteral(),
                SIMILAR_DIARY_LIMIT
        );
        if (similarDiaries.isEmpty()) {
            return Map.of();
        }

        Map<Integer, Double> scores = new HashMap<>();
        for (SimilarDiaryMatch match : similarDiaries) {
            List<Recommendation> recommendations = recommendationPort.findByUserIdAndSessionId(userId, match.getSessionId());
            for (Recommendation recommendation : recommendations) {
                if (recommendation.getFeedbackScore() == null) {
                    continue;
                }
                double score = match.getSimilarity() * normalizeFeedbackScore(recommendation.getFeedbackScore());
                scores.merge(recommendation.getActivityId(), score, Double::sum);
            }
        }
        return scores;
    }

    private void updateCandidateFeedback(UUID userId, Recommendation recommendation) {
        ActivityCatalog activity = activityCatalogPort.findById(recommendation.getActivityId()).orElse(null);
        if (activity == null) {
            return;
        }

        List<RecommendationCandidateLink> links = recommendationCandidateLinkPort.findByRecommendationId(recommendation.getRecId());
        if (links.isEmpty()) {
            return;
        }

        Map<Integer, UserActionCandidate> candidateMap = new HashMap<>();
        for (UserActionCandidate candidate : userActionCandidatePort.findByUserIdAndAxis(userId, recommendation.getSelectedAxis(), CANDIDATE_FEEDBACK_LIMIT)) {
            candidateMap.put(candidate.getCandidateId(), candidate);
        }

        for (RecommendationCandidateLink link : links) {
            UserActionCandidate candidate = candidateMap.get(link.getCandidateId());
            if (candidate == null) {
                continue;
            }

            candidate.setRecommendationCount((candidate.getRecommendationCount() != null ? candidate.getRecommendationCount() : 0) + 1);
            if (Boolean.TRUE.equals(recommendation.getIsSuccess())) {
                candidate.setHighScoreCount((candidate.getHighScoreCount() != null ? candidate.getHighScoreCount() : 0) + 1);
            }

            if (candidate.getPromotedActivityId() == null
                    && (candidate.getHighScoreCount() != null ? candidate.getHighScoreCount() : 0) >= CANDIDATE_PROMOTION_SCORE_THRESHOLD) {
                candidate.setPromotedActivityId(resolvePromotedActivityId(candidate, activity));
            }

            userActionCandidatePort.update(candidate);
        }
    }

    private Integer resolvePromotedActivityId(UserActionCandidate candidate, ActivityCatalog matchedActivity) {
        if (matchedActivity != null) {
            return matchedActivity.getActivityId();
        }

        ActivityCatalog existing = activityCatalogPort.findByTargetAxisAndTitle(candidate.getSelectedAxis(), candidate.getSourceTag())
                .orElse(null);
        if (existing != null) {
            return existing.getActivityId();
        }

        ActivityCatalog created = new ActivityCatalog();
        created.setTargetAxis(candidate.getSelectedAxis());
        created.setTitle(candidate.getSourceTag());
        created.setDescription("사용자 평점으로 검증된 개인 행동 후보");
        created.setDurationMin(10);
        created.setPlaceType("any");
        created.setSocialType("solo");
        created.setIntensity("low");
        created.setCategory("emotional");
        activityCatalogPort.save(created);
        return created.getActivityId();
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
            case "AXIS_PHYSICAL", "PHYSICAL", "VITALITY", "ENERGY" -> "AXIS_PHYSICAL";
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

    private double calculateContextScore(ActivityCatalog candidate, ContextSignals signals) {
        double score = 0.0d;

        if (signals.hasExistingTodo()) {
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

        boolean hasExistingTodo = todos.stream().anyMatch(todo ->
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
                hasExistingTodo,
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
            impression.setScoreSimilarity(candidate.similarSituationScore());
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

    private String normalizeTag(String tag) {
        if (tag == null) {
            return null;
        }
        String normalized = normalizeCompact(tag);
        if (normalized.length() < 2 || normalized.length() > 20) {
            return null;
        }
        return normalized;
    }

    private String normalizeCompact(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.replaceAll("\\s+", "").toLowerCase();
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

    private Map<String, String> buildWellnessTrend(UUID userId, Map<String, Double> currentScores) {
        Map<String, String> trend = new HashMap<>();
        if (currentScores == null || currentScores.isEmpty()) {
            return trend;
        }

        LocalDate today = LocalDate.now(KST);
        List<DailyInsight> recentInsights = dailyInsightPort.findByUserIdWithDateRange(
                userId, today.minusDays(3), today.minusDays(1));

        if (recentInsights.isEmpty()) {
            return trend;
        }

        Map<String, Double> avgPast = new HashMap<>();
        int count = 0;
        for (DailyInsight past : recentInsights) {
            Map<String, Double> pastScores = parseJsonMap(
                    past.getSixStateScoresJson() != null ? past.getSixStateScoresJson() : past.getWellnessScoresJson());
            if (pastScores.isEmpty()) continue;
            count++;
            for (Map.Entry<String, Double> entry : pastScores.entrySet()) {
                avgPast.merge(entry.getKey(), entry.getValue(), Double::sum);
            }
        }
        if (count == 0) return trend;
        for (String key : avgPast.keySet()) {
            avgPast.put(key, avgPast.get(key) / count);
        }

        for (String axis : currentScores.keySet()) {
            double current = currentScores.getOrDefault(axis, 0.5);
            double past = avgPast.getOrDefault(axis, 0.5);
            double diff = current - past;
            if (diff >= 0.1) {
                trend.put(axis, "rising");
            } else if (diff <= -0.1) {
                trend.put(axis, "falling");
            } else {
                trend.put(axis, "stable");
            }
        }
        return trend;
    }

    /**
     * 투두 상태에 따른 암묵적 부정 피드백 강도 반환.
     * 0이면 부정 피드백 없음, 양수이면 beta에 가산할 값.
     */
    private double resolveImplicitFeedback(TodoItem todo) {
        if (Boolean.TRUE.equals(todo.getIsCompleted())) {
            return 0.0;  // 완료됨 → 긍정 (별도 처리)
        }
        String status = todo.getStatus();
        if ("rejected".equals(status)) {
            return 0.3;  // 거절
        }
        if ("pending".equals(status)) {
            return 0.1;  // 무시 (수락도 거절도 안 함)
        }
        if ("accepted".equals(status) && !Boolean.TRUE.equals(todo.getIsCompleted())) {
            return 0.5;  // 수락했지만 미완료
        }
        return 0.0;
    }

    private double calculateTrendBonus(String targetAxis, Map<String, String> wellnessTrend) {
        if (wellnessTrend == null || wellnessTrend.isEmpty()) {
            return 1.0;
        }
        String trend = wellnessTrend.getOrDefault(targetAxis, "stable");
        return switch (trend) {
            case "falling" -> 1.25;
            case "rising" -> 1.1;
            default -> 1.0;
        };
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
            double similarSituationScore,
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
            boolean hasExistingTodo,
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
