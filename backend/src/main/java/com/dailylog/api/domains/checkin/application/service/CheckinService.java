package com.dailylog.api.domains.checkin.application.service;

import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinRequest;
import com.dailylog.api.domains.checkin.adapter.in.web.dto.CheckinResponse;
import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import com.dailylog.api.domains.checkin.application.port.out.ConversationMessagePort;
import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationMessage;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import com.dailylog.api.domains.recommendation.application.port.in.FeedbackUseCase;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.DiaryEmbeddingPort;
import com.dailylog.api.domains.recommendation.application.port.out.UserActionCandidatePort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
import com.dailylog.api.domains.recommendation.domain.model.UserActionCandidate;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.external.ai.AiServerClient;
import com.dailylog.api.global.external.ai.dto.AiRequest;
import com.dailylog.api.global.external.ai.dto.AiResponse;
import com.dailylog.api.infrastructure.kafka.DiaryGeneratedEvent;
import com.dailylog.api.infrastructure.kafka.DiaryGeneratedEventPublisher;
import com.dailylog.api.infrastructure.observability.ApiMetrics;
import com.dailylog.api.infrastructure.redis.RateLimitService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinService implements CheckinUseCase {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final LocalTime BUSINESS_DAY_START = LocalTime.of(5, 0);
    private static final int ACTION_TAG_PROMOTION_THRESHOLD = 2;
    private static final double ACTION_TAG_POSITIVE_HAPPINESS_THRESHOLD = 0.3d;
    private static final Pattern ACTION_TOKEN_SPLIT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\p{IsIdeographic}]+");

    private final ConversationSessionPort sessionPort;
    private final ConversationMessagePort messagePort;
    private final DiaryPort diaryPort;
    private final TodoItemPort todoItemPort;
    private final DailyInsightPort dailyInsightPort;
    private final DiaryEmbeddingPort diaryEmbeddingPort;
    private final UserActionCandidatePort userActionCandidatePort;
    private final FeedbackUseCase feedbackUseCase;
    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final AiServerClient aiServerClient;
    private final DiaryGeneratedEventPublisher diaryGeneratedEventPublisher;
    private final RateLimitService rateLimitService;
    private final ApiMetrics apiMetrics;
    private final ObjectMapper objectMapper;

    @Value("${ai.server.embedding-enabled:false}")
    private boolean embeddingEnabled;

    private static final int TURN_LIMIT = 12;
    private static final int MIN_SLOTS_FOR_FINISH = 5;
    private static final List<String> SLOTS = List.of(
            "event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection"
    );
    private static final Map<String, String> FALLBACK_QUESTIONS = Map.of(
            "event", "오늘 어떤 일이 있었어?",
            "emotion", "오늘 어떤 감정이 가장 강하게 들었어?",
            "cause", "그 감정이 왜 들었던 것 같아?",
            "highlight", "오늘 하루 중 가장 좋았던 순간은?",
            "challenge", "오늘 힘들었던 점이 있었어?",
            "tomorrow", "내일은 어떻게 보내고 싶어?",
            "reflection", "오늘 하루를 한 마디로 표현하면?"
    );
    private static final Map<String, String> QUESTION_TO_SLOT = FALLBACK_QUESTIONS.entrySet().stream()
            .collect(java.util.stream.Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

    @Override
    @Transactional
    public CheckinResponse.Start start(UUID userId, CheckinRequest.Start request) {
        LocalDate date;
        try {
            date = (request.getDateLocal() != null)
                    ? LocalDate.parse(request.getDateLocal())
                    : currentBusinessDate();
        } catch (java.time.format.DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        boolean forceNew = Boolean.TRUE.equals(request.getForceNew());
        Optional<ConversationSession> existing = forceNew
                ? Optional.empty()
                : sessionPort.findByUserIdAndSessionDate(userId, date);

        if (existing.isPresent()) {
            ConversationSession session = existing.get();
            int turnCount = messagePort.countBySessionId(session.getSessionId()) / 2;
            Diary existingDiary = diaryPort.findByUserIdAndSessionId(userId, session.getSessionId()).orElse(null);
            String status = session.getIsCompleted()
                    ? (existingDiary != null ? "generated" : "finished")
                    : "active";

            return CheckinResponse.Start.builder()
                    .sessionId(session.getSessionId())
                    .entryId(existingDiary != null ? String.valueOf(existingDiary.getDiaryId()) : null)
                    .sessionDate(session.getSessionDate())
                    .status(status)
                    .turnCount(turnCount)
                    .turnLimit(TURN_LIMIT)
                    .build();
        }

        feedbackUseCase.measurePreviousEffect(userId);

        ConversationSession session = new ConversationSession();
        session.setUserId(userId);
        session.setSessionDate(date);
        session.setSlotStatusJson("{}");
        session.setIsCompleted(false);
        sessionPort.save(session);

        return CheckinResponse.Start.builder()
                .sessionId(session.getSessionId())
                .entryId(null)
                .sessionDate(date)
                .status("active")
                .turnCount(0)
                .turnLimit(TURN_LIMIT)
                .build();
    }

    @Override
    @Transactional
    public CheckinResponse.NextQuestion next(UUID userId, UUID sessionId) {
        ConversationSession session = sessionPort.findById(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKIN_SESSION_NOT_FOUND));

        if (session.getIsCompleted()) {
            throw new BusinessException(ErrorCode.CHECKIN_ALREADY_COMPLETED);
        }

        RateLimitService.RateLimitResult rateLimit = rateLimitService.check(userId, RateLimitService.LimitKey.CHECKIN_QUESTION);
        if (!rateLimit.isAllowed()) {
            apiMetrics.recordRateLimitHit("CHECKIN_QUESTION");
            throw new BusinessException(ErrorCode.CHECKIN_RATE_LIMIT);
        }

        Map<String, String> slotStatus = parseSlotStatus(session.getSlotStatusJson());
        String nextSlot = findNextSlot(slotStatus);

        List<ConversationMessage> messages = messagePort.findBySessionIdOrderByCreatedAt(sessionId);
        List<Map<String, String>> messageList = messages.stream()
                .map(m -> Map.of("role", m.getRole(), "content", m.getContent()))
                .toList();

        int turnCount = messageList.size() / 2;

        AiResponse.CheckinNext aiResponse = aiServerClient.checkinNext(
                AiRequest.CheckinNext.builder()
                        .userKey(userId.toString())
                        .sessionId(session.getSessionId().toString())
                        .dateLocal(session.getSessionDate().toString())
                        .turnCount(turnCount)
                        .turnLimit(TURN_LIMIT)
                        .alreadyExtracted(slotStatus)
                        .conversationHistory(messageList)
                        .messages(messageList)
                        .currentSlot(nextSlot)
                        .build()
        );

        String question;
        String slot;
        String type = "text";
        String inputType = null;
        List<String> choices = null;
        Map<String, Integer> scale = null;
        String reason = null;
        String modelVersion = null;

        if (aiResponse != null && aiResponse.getEffectiveQuestion() != null) {
            question = aiResponse.getEffectiveQuestion();
            slot = aiResponse.getSlot() != null ? aiResponse.getSlot() : nextSlot;
            type = aiResponse.getType() != null ? aiResponse.getType() : "text";
            inputType = aiResponse.getInputType();
            choices = aiResponse.getChoices();
            scale = aiResponse.getScale();
            reason = aiResponse.getReason();
            modelVersion = aiResponse.getModelVersion();
        } else {
            question = FALLBACK_QUESTIONS.getOrDefault(nextSlot, "How was your day?");
            slot = nextSlot;
        }

        // AI가 finish 신호를 보내도 아직 채우지 못한 슬롯이 있으면 계속 질문
        int filledCountNow = (int) slotStatus.values().stream().filter("filled"::equals).count();
        if ("finish".equals(type) && filledCountNow < MIN_SLOTS_FOR_FINISH) {
            question = FALLBACK_QUESTIONS.getOrDefault(nextSlot, "How was your day?");
            slot = nextSlot;
            type = "text";
            inputType = null;
            choices = null;
            scale = null;
        }

        return CheckinResponse.NextQuestion.builder()
                .type(type)
                .slot(slot)
                .question(question)
                .inputType(inputType)
                .choices(choices)
                .scale(scale)
                .reason(reason)
                .modelVersion(modelVersion)
                .build();
    }

    @Override
    @Transactional
    public CheckinResponse.Answer answer(UUID userId, CheckinRequest.Answer request) {
        ConversationSession session = sessionPort.findById(request.getSessionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKIN_SESSION_NOT_FOUND));

        if (session.getIsCompleted()) {
            throw new BusinessException(ErrorCode.CHECKIN_ALREADY_COMPLETED);
        }

        String slot = request.getSlot();
        String fallbackQuestion = FALLBACK_QUESTIONS.getOrDefault(slot, slot);

        ConversationMessage assistantMsg = new ConversationMessage();
        assistantMsg.setSessionId(request.getSessionId());
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(fallbackQuestion);
        messagePort.save(assistantMsg);

        ConversationMessage userMsg = new ConversationMessage();
        userMsg.setSessionId(request.getSessionId());
        userMsg.setRole("user");
        userMsg.setContent(request.getContent());
        messagePort.save(userMsg);

        Map<String, String> slotStatus = parseSlotStatus(session.getSlotStatusJson());
        slotStatus.put(slot, "filled");
        session.setSlotStatusJson(toJson(slotStatus));

        int filledCount = (int) slotStatus.values().stream().filter("filled"::equals).count();
        int turnCount = messagePort.countBySessionId(request.getSessionId()) / 2;
        boolean completed = filledCount >= SLOTS.size() || turnCount >= TURN_LIMIT;
        if (completed) {
            session.setIsCompleted(true);
        }
        sessionPort.update(session);

        String nextSlot = completed ? null : findNextSlot(slotStatus);

        return CheckinResponse.Answer.builder()
                .ok(true)
                .turnCount(turnCount)
                .status(completed ? "completed" : "active")
                .filledCount(filledCount)
                .nextSlot(nextSlot)
                .slotStatus(slotStatus)
                .build();
    }

    @Override
    @Transactional
    public CheckinResponse.Finish finish(UUID userId, CheckinRequest.Finish request) {
        ConversationSession session = sessionPort.findById(request.getSessionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKIN_SESSION_NOT_FOUND));

        Map<String, String> slotStatus = parseSlotStatus(session.getSlotStatusJson());
        int filledCount = (int) slotStatus.values().stream().filter("filled"::equals).count();
        if (filledCount < MIN_SLOTS_FOR_FINISH) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        RateLimitService.RateLimitResult rateLimit = rateLimitService.peek(userId, RateLimitService.LimitKey.DIARY_GENERATE);
        if (!rateLimit.isAllowed()) {
            apiMetrics.recordRateLimitHit("DIARY_GENERATE");
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }

        session.setIsCompleted(true);
        sessionPort.update(session);

        Map<String, Object> slotsData = buildSlotsData(session.getSessionId());
        AiResponse.DiaryGenerate aiResult = aiServerClient.diaryGenerate(
                AiRequest.DiaryGenerate.builder()
                        .userKey(userId.toString())
                        .sessionId(session.getSessionId().toString())
                        .slots(slotsData)
                        .stylePrefs(Map.of("tone", "warm"))
                        .build()
        );

        if (aiResult == null) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }

        List<String> mergedTags = mergeDistinct(aiResult.getTags(), aiResult.getActionTags());

        Diary diary = Diary.builder()
                .sessionId(session.getSessionId())
                .userId(userId)
                .title(aiResult.getTitle())
                .body(aiResult.getBody())
                .tagsJson(toJson(mergedTags))
                .highlightsJson(toJson(aiResult.getHighlights()))
                .challengesJson(toJson(aiResult.getChallenges()))
                .build();
        diaryPort.save(diary);

        String selectedAxis = resolveSelectedAxis(aiResult);

        DailyInsight insight = new DailyInsight();
        insight.setSessionId(session.getSessionId());
        insight.setUserId(userId);
        insight.setEkmanEmotionsJson(toJson(aiResult.getEkmanEmotions()));
        insight.setWellnessScoresJson(toJson(aiResult.getWellnessScores()));
        insight.setSixStateScoresJson(toJson(aiResult.getWellnessScores()));
        insight.setSelectedAxis(selectedAxis != null ? selectedAxis : "AXIS_EMOTIONAL");
        dailyInsightPort.save(insight);

        persistActionTagCandidates(
                userId,
                selectedAxis,
                aiResult.getActionTags(),
                aiResult.getEkmanEmotions(),
                aiResult.getDominantEmotion()
        );

        diaryGeneratedEventPublisher.publish(DiaryGeneratedEvent.builder()
                .userId(userId)
                .sessionId(session.getSessionId())
                .selectedAxis(selectedAxis)
                .actionTags(aiResult.getActionTags())
                .happinessScore(aiResult.getEkmanEmotions() != null
                        ? aiResult.getEkmanEmotions().getOrDefault("happiness", 0.0d)
                        : 0.0d)
                .dominantEmotion(aiResult.getDominantEmotion())
                .tomorrowActionContent(aiResult.getTomorrowAction() != null
                        ? aiResult.getTomorrowAction().getContent()
                        : null)
                .build());

        triggerEmbedding(userId, diary.getDiaryId(), diary.getBody());

        Recommendation recommendation = null;
        try {
            feedbackUseCase.generateRecommendation(userId, session.getSessionId());
            recommendation = recommendationPort.findByUserIdAndSessionId(userId, session.getSessionId())
                    .stream()
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.warn("추천 생성 실패 (일기는 정상 생성됨): {}", e.getMessage());
        }

        // 추천 생성 실패 시 해당 축의 기본 활동으로 fallback
        ActivityCatalog fallbackActivity = null;
        if (recommendation == null) {
            String axis = normalizeAxisCode(selectedAxis);
            fallbackActivity = activityCatalogPort.findByTargetAxis(axis).stream().findFirst().orElse(null);
            log.info("추천 fallback 활동: axis={}, activity={}", axis, fallbackActivity != null ? fallbackActivity.getTitle() : "없음");
        }

        TodoItem recommendedTodo = createRecommendedTodo(userId, session.getSessionId(), recommendation);
        TodoItem tomorrowTodo = createTomorrowActionTodo(userId, session.getSessionId(), aiResult.getTomorrowAction());

        String dominantEmotion = "neutral";
        if (aiResult.getEkmanEmotions() != null && !aiResult.getEkmanEmotions().isEmpty()) {
            dominantEmotion = aiResult.getEkmanEmotions().entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("neutral");
        }

        rateLimitService.consume(userId, RateLimitService.LimitKey.DIARY_GENERATE);

        boolean hasSchedule = aiResult.getTomorrowAction() != null && aiResult.getTomorrowAction().isHasSchedule();
        String tomorrowContent = aiResult.getTomorrowAction() != null ? aiResult.getTomorrowAction().getContent() : null;

        return CheckinResponse.Finish.builder()
                .entryId(String.valueOf(diary.getDiaryId()))
                .diary(CheckinResponse.DiaryData.builder()
                        .title(diary.getTitle())
                        .content(diary.getBody())
                        .tags(mergedTags)
                        .moodVector(aiResult.getWellnessScores())
                        .dominantEmotion(dominantEmotion)
                        .ekmanEmotions(aiResult.getEkmanEmotions())
                        .wellnessMetrics(aiResult.getWellnessScores())
                        .highlights(aiResult.getHighlights())
                        .challenges(aiResult.getChallenges())
                        .modelVersion("diary-v2")
                        .build())
                .tomorrowAction(tomorrowContent != null && !tomorrowContent.isBlank()
                        ? CheckinResponse.TomorrowActionData.builder()
                        .scheduleContent(tomorrowContent)
                        .hasSchedule(hasSchedule)
                        .todoId(tomorrowTodo != null ? tomorrowTodo.getTodoId() : null)
                        .build()
                        : null)
                .activityRecommendation(recommendation != null
                        ? CheckinResponse.ActivityRecommendationData.builder()
                        .recId(recommendation.getRecId())
                        .activityId(recommendation.getActivityId())
                        .title(findActivityTitle(recommendation.getActivityId()))
                        .description(findActivityDescription(recommendation.getActivityId()))
                        .selectedAxis(recommendation.getSelectedAxis())
                        .reasonText(recommendation.getReasonText())
                        .todoId(recommendedTodo != null ? recommendedTodo.getTodoId() : null)
                        .build()
                        : fallbackActivity != null
                        ? CheckinResponse.ActivityRecommendationData.builder()
                        .activityId(fallbackActivity.getActivityId())
                        .title(fallbackActivity.getTitle())
                        .description(fallbackActivity.getDescription())
                        .selectedAxis(fallbackActivity.getTargetAxis())
                        .reasonText("오늘의 웰니스를 위해 " + fallbackActivity.getTitle() + "을(를) 추천합니다.")
                        .build()
                        : null)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CheckinResponse.YesterdayTodos getYesterdayTodos(UUID userId) {
        LocalDate targetDate = currentBusinessDate().minusDays(1);
        ConversationSession session = sessionPort.findByUserIdAndSessionDate(userId, targetDate).orElse(null);

        List<CheckinResponse.TodoSummary> todos = List.of();
        if (session != null) {
            todos = todoItemPort.findByUserIdAndSessionId(userId, session.getSessionId()).stream()
                    .map(todo -> CheckinResponse.TodoSummary.builder()
                            .todoId(todo.getTodoId())
                            .content(todo.getContent())
                            .dueDate(todo.getDueDate() != null ? todo.getDueDate().toString() : null)
                            .build())
                    .toList();
        }

        boolean alreadyRated = !feedbackUseCase.getPending(userId).isPending();

        return CheckinResponse.YesterdayTodos.builder()
                .date(targetDate.toString())
                .todos(todos)
                .tomorrowAction(Map.of())
                .alreadyRated(alreadyRated)
                .build();
    }

    @Override
    @Transactional
    public void recordTodoDecision(UUID userId, Integer todoId, CheckinRequest.TodoDecision request) {
        if (request == null || request.getRegistered() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        TodoItem todo = todoItemPort.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT));

        if (!userId.equals(todo.getUserId())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        todo.setStatus(request.getRegistered() ? "accepted" : "rejected");
        todo.setDecisionAt(OffsetDateTime.now(KST));
        todoItemPort.update(todo);
    }

    protected void triggerEmbedding(UUID userId, Integer diaryId, String text) {
        if (!embeddingEnabled) {
            log.debug("AI embedding disabled. skip diaryId={}", diaryId);
            return;
        }
        try {
            AiResponse.Embed response = aiServerClient.embedEntry(AiRequest.Embed.builder()
                    .entryId(String.valueOf(diaryId))
                    .content(text)
                    .tags(List.of())
                    .build());
            if (response == null || response.getEmbedding() == null || response.getEmbedding().isEmpty()) {
                log.warn("Embedding response is empty. skip diaryId={}", diaryId);
                return;
            }
            DiaryEmbedding diaryEmbedding = new DiaryEmbedding();
            diaryEmbedding.setDiaryId(diaryId);
            diaryEmbedding.setUserId(userId);
            diaryEmbedding.setEmbeddingLiteral(toVectorLiteral(response.getEmbedding()));
            diaryEmbedding.setModelVersion(response.getModelVersion() != null ? response.getModelVersion() : "text-embedding-3-small");
            diaryEmbeddingPort.save(diaryEmbedding);
        } catch (Exception e) {
            log.warn("Embedding call failed: {}", e.getMessage());
        }
    }

    private String toVectorLiteral(List<Double> embedding) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < embedding.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(embedding.get(i));
        }
        builder.append(']');
        return builder.toString();
    }

    private String findNextSlot(Map<String, String> slotStatus) {
        for (String slot : SLOTS) {
            if (!"filled".equals(slotStatus.get(slot))) {
                return slot;
            }
        }
        return SLOTS.get(0);
    }

    private Map<String, String> parseSlotStatus(String json) {
        if (json == null || json.isBlank() || "{}".equals(json)) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return new LinkedHashMap<>();
        }
    }

    private Map<String, Object> buildSlotsData(UUID sessionId) {
        List<ConversationMessage> messages = messagePort.findBySessionIdOrderByCreatedAt(sessionId);
        Map<String, Object> slotsData = new LinkedHashMap<>();
        String currentSlot = null;

        for (ConversationMessage message : messages) {
            if ("assistant".equals(message.getRole())) {
                currentSlot = QUESTION_TO_SLOT.get(message.getContent());
                continue;
            }

            if ("user".equals(message.getRole()) && currentSlot != null) {
                slotsData.put(currentSlot, message.getContent());
                currentSlot = null;
            }
        }

        return slotsData;
    }

    private LocalDate currentBusinessDate() {
        OffsetDateTime now = OffsetDateTime.now(KST);
        return now.toLocalTime().isBefore(BUSINESS_DAY_START)
                ? now.toLocalDate().minusDays(1)
                : now.toLocalDate();
    }

    private String resolveSelectedAxis(AiResponse.DiaryGenerate aiResult) {
        Map<String, Double> scores = aiResult.getWellnessScores();
        if (scores == null || scores.isEmpty()) {
            return normalizeAxisCode(aiResult.getSelectedAxis());
        }

        String lowestAxis = scores.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(aiResult.getSelectedAxis());
        return normalizeAxisCode(lowestAxis);
    }

    private String findActivityTitle(Integer activityId) {
        return findActivity(activityId)
                .map(ActivityCatalog::getTitle)
                .orElse(null);
    }

    private String findActivityDescription(Integer activityId) {
        return findActivity(activityId)
                .map(ActivityCatalog::getDescription)
                .orElse(null);
    }

    private TodoItem createRecommendedTodo(UUID userId, UUID sessionId, Recommendation recommendation) {
        if (recommendation == null) {
            return null;
        }

        String content = findActivityTitle(recommendation.getActivityId());
        if (content == null || content.isBlank()) {
            content = recommendation.getReasonText();
        }
        if (content == null || content.isBlank()) {
            return null;
        }

        TodoItem todo = new TodoItem();
        todo.setUserId(userId);
        todo.setSessionId(sessionId);
        todo.setContent(content);
        todo.setDueDate(null);
        todo.setStatus("pending");
        todo.setIsCompleted(false);
        todo.setActivityId(recommendation.getActivityId());
        todo.setRecommendedRecId(recommendation.getRecId());
        todo.setTodoType("activity_recommendation");
        todoItemPort.save(todo);
        return todo;
    }

    private TodoItem createTomorrowActionTodo(UUID userId, UUID sessionId, AiResponse.TomorrowAction tomorrowAction) {
        if (tomorrowAction == null || tomorrowAction.getContent() == null || tomorrowAction.getContent().isBlank()) {
            return null;
        }

        TodoItem todo = new TodoItem();
        todo.setUserId(userId);
        todo.setSessionId(sessionId);
        todo.setContent(tomorrowAction.getContent());
        todo.setDueDate(null);
        todo.setStatus("accepted");
        todo.setIsCompleted(false);
        todo.setTodoType("user_plan");
        todoItemPort.save(todo);
        return todo;
    }

    private Optional<ActivityCatalog> findActivity(Integer activityId) {
        if (activityId == null) {
            return Optional.empty();
        }
        return activityCatalogPort.findById(activityId);
    }

    private void persistActionTagCandidates(UUID userId,
                                            String selectedAxis,
                                            List<String> actionTags,
                                            Map<String, Double> emotions,
                                            String dominantEmotion) {
        if (actionTags == null || actionTags.isEmpty()) {
            return;
        }

        double happiness = emotions != null ? emotions.getOrDefault("happiness", 0.0d) : 0.0d;
        boolean positive = happiness >= ACTION_TAG_POSITIVE_HAPPINESS_THRESHOLD
                || "happiness".equalsIgnoreCase(dominantEmotion);

        for (String actionTag : actionTags) {
            String normalized = normalizeActionTag(actionTag);
            if (normalized == null) {
                continue;
            }

            UserActionCandidate candidate = userActionCandidatePort
                    .findByUserIdAndAxisAndNormalizedAction(userId, selectedAxis, normalized)
                    .orElseGet(() -> {
                        UserActionCandidate created = new UserActionCandidate();
                        created.setUserId(userId);
                        created.setSelectedAxis(selectedAxis);
                        created.setSourceTag(actionTag.trim());
                        created.setNormalizedAction(normalized);
                        created.setSeenCount(0);
                        created.setPositiveCount(0);
                        return created;
                    });

            candidate.setSourceTag(actionTag.trim());
            candidate.setSeenCount((candidate.getSeenCount() != null ? candidate.getSeenCount() : 0) + 1);
            candidate.setPositiveCount((candidate.getPositiveCount() != null ? candidate.getPositiveCount() : 0) + (positive ? 1 : 0));
            candidate.setLastHappinessScore(happiness);

            candidate.setRecommendationCount(candidate.getRecommendationCount() != null ? candidate.getRecommendationCount() : 0);
            candidate.setHighScoreCount(candidate.getHighScoreCount() != null ? candidate.getHighScoreCount() : 0);

            if (candidate.getCandidateId() == null) {
                userActionCandidatePort.save(candidate);
            } else {
                userActionCandidatePort.update(candidate);
            }
        }
    }

    private Optional<ActivityCatalog> findExistingActivityByTitle(String selectedAxis, String actionTag) {
        List<ActivityCatalog> axisActivities = activityCatalogPort.findByTargetAxis(selectedAxis);
        String normalized = normalizeActionTag(actionTag);
        return axisActivities.stream()
                .filter(activity -> normalized != null && normalized.equals(normalizeActionTag(activity.getTitle())))
                .findFirst()
                .or(() -> activityCatalogPort.findByTargetAxisAndTitle(selectedAxis, actionTag != null ? actionTag.trim() : null));
    }

    private ActivityCatalog createPromotedActivity(String selectedAxis, String actionTag) {
        ActivityCatalog activity = new ActivityCatalog();
        activity.setTargetAxis(selectedAxis);
        activity.setTitle(actionTag.trim());
        activity.setDescription("사용자의 긍정 행동 패턴에서 확장된 추천 활동");
        activity.setDurationMin(defaultDuration(selectedAxis));
        activity.setPlaceType("any");
        activity.setSocialType(defaultSocialType(selectedAxis));
        activity.setIntensity(defaultIntensity(selectedAxis));
        activity.setCategory(defaultCategory(selectedAxis));
        activityCatalogPort.save(activity);
        return activity;
    }

    private Integer defaultDuration(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_PHYSICAL" -> 15;
            case "AXIS_OCCUPATIONAL", "AXIS_INTELLECTUAL" -> 20;
            default -> 10;
        };
    }

    private String defaultSocialType(String selectedAxis) {
        return "AXIS_SOCIAL".equals(selectedAxis) ? "group" : "solo";
    }

    private String defaultIntensity(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_OCCUPATIONAL", "AXIS_INTELLECTUAL" -> "medium";
            default -> "low";
        };
    }

    private String defaultCategory(String selectedAxis) {
        return switch (selectedAxis) {
            case "AXIS_PHYSICAL" -> "physical";
            case "AXIS_SOCIAL" -> "social";
            case "AXIS_INTELLECTUAL" -> "growth";
            case "AXIS_OCCUPATIONAL" -> "work";
            case "AXIS_SPIRITUAL" -> "mindful";
            default -> "emotional";
        };
    }

    private String normalizeActionTag(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().toLowerCase();
        if (trimmed.isBlank()) {
            return null;
        }
        String normalized = canonicalizeActionTag(trimmed);
        if (normalized == null) {
            normalized = ACTION_TOKEN_SPLIT.matcher(trimmed).replaceAll("");
        }
        return normalized.isBlank() ? null : normalized;
    }

    private String canonicalizeActionTag(String value) {
        if (containsAny(value, "rest", "relax", "recharge", "recover", "recovery", "break")) {
            return "restrecovery";
        }
        if (containsAny(value, "reflect", "reflection", "self-awareness", "self awareness", "awareness")) {
            return "selfreflection";
        }
        if (containsAny(value, "journal", "journaling", "write")) {
            return "journaling";
        }
        if (containsAny(value, "talk", "conversation", "chat", "connect", "connection")) {
            return "socialconnection";
        }
        if (containsAny(value, "walk", "stroll", "hike", "산책")) {
            return "walking";
        }
        if (containsAny(value, "music", "listen")) {
            return "musiclistening";
        }
        if (containsAny(value, "emotion", "emotional", "self-expression", "self expression", "express")) {
            return "emotionalprocessing";
        }
        if (containsAny(value, "small moments", "gratitude", "appreciate", "mindful", "mindfulness")) {
            return "mindfulappreciation";
        }
        return null;
    }

    private boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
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

    private List<String> mergeDistinct(List<String> baseTags, List<String> actionTags) {
        LinkedHashSet<String> merged = new LinkedHashSet<>();
        if (baseTags != null) {
            for (String tag : baseTags) {
                if (tag != null && !tag.isBlank()) {
                    merged.add(tag.trim());
                }
            }
        }
        if (actionTags != null) {
            for (String tag : actionTags) {
                if (tag != null && !tag.isBlank()) {
                    merged.add(tag.trim());
                }
            }
        }
        return List.copyOf(merged);
    }

    private String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
