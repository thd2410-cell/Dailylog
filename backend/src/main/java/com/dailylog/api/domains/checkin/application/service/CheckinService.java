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
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.DiaryEmbeddingPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.DiaryEmbedding;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinService implements CheckinUseCase {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final LocalTime BUSINESS_DAY_START = LocalTime.of(5, 0);

    private final ConversationSessionPort sessionPort;
    private final ConversationMessagePort messagePort;
    private final DiaryPort diaryPort;
    private final TodoItemPort todoItemPort;
    private final DailyInsightPort dailyInsightPort;
    private final DiaryEmbeddingPort diaryEmbeddingPort;
    private final FeedbackUseCase feedbackUseCase;
    private final RecommendationPort recommendationPort;
    private final AiServerClient aiServerClient;
    private final RateLimitService rateLimitService;
    private final ApiMetrics apiMetrics;
    private final ObjectMapper objectMapper;

    @Value("${ai.server.embedding-enabled:false}")
    private boolean embeddingEnabled;

    private static final int TURN_LIMIT = 7;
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
        LocalDate date = (request.getDateLocal() != null)
                ? LocalDate.parse(request.getDateLocal())
                : currentBusinessDate();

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
        if ("finish".equals(type) && filledCountNow < TURN_LIMIT) {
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
        boolean completed = filledCount >= TURN_LIMIT;
        if (completed) {
            session.setIsCompleted(true);
        }
        sessionPort.update(session);

        String nextSlot = completed ? null : findNextSlot(slotStatus);

        int turnCount = messagePort.countBySessionId(request.getSessionId()) / 2;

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

        Diary diary = Diary.builder()
                .sessionId(session.getSessionId())
                .userId(userId)
                .title(aiResult.getTitle())
                .body(aiResult.getBody())
                .tagsJson(toJson(aiResult.getTags()))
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

        TodoItem extractedTodo = null;
        if (aiResult.getTomorrowAction() != null && aiResult.getTomorrowAction().isHasSchedule()) {
            extractedTodo = new TodoItem();
            extractedTodo.setUserId(userId);
            extractedTodo.setSessionId(session.getSessionId());
            extractedTodo.setContent(aiResult.getTomorrowAction().getContent());
            extractedTodo.setDueDate(null);
            extractedTodo.setStatus("pending");
            extractedTodo.setIsCompleted(false);
            todoItemPort.save(extractedTodo);
        }

        triggerEmbedding(userId, diary.getDiaryId(), diary.getBody());

        feedbackUseCase.generateRecommendation(userId, session.getSessionId());

        if (extractedTodo != null) {
            Recommendation recommendation = recommendationPort.findByUserIdAndSessionId(userId, session.getSessionId())
                    .stream()
                    .findFirst()
                    .orElse(null);
            if (recommendation != null) {
                extractedTodo.setActivityId(recommendation.getActivityId());
                extractedTodo.setRecommendedRecId(recommendation.getRecId());
                todoItemPort.update(extractedTodo);
            }
        }
        Map<String, Object> tomorrowActionMap = new LinkedHashMap<>();
        if (aiResult.getTomorrowAction() != null) {
            tomorrowActionMap.put("content", aiResult.getTomorrowAction().getContent());
            tomorrowActionMap.put("hasSchedule", aiResult.getTomorrowAction().isHasSchedule());
            if (extractedTodo != null) {
                tomorrowActionMap.put("todoId", extractedTodo.getTodoId());
            }
        }

        String dominantEmotion = "neutral";
        if (aiResult.getEkmanEmotions() != null && !aiResult.getEkmanEmotions().isEmpty()) {
            dominantEmotion = aiResult.getEkmanEmotions().entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("neutral");
        }

        rateLimitService.consume(userId, RateLimitService.LimitKey.DIARY_GENERATE);

        return CheckinResponse.Finish.builder()
                .entryId(String.valueOf(diary.getDiaryId()))
                .diary(CheckinResponse.DiaryData.builder()
                        .title(diary.getTitle())
                        .content(diary.getBody())
                        .tags(aiResult.getTags())
                        .moodVector(aiResult.getWellnessScores())
                        .dominantEmotion(dominantEmotion)
                        .ekmanEmotions(aiResult.getEkmanEmotions())
                        .wellnessMetrics(aiResult.getWellnessScores())
                        .tomorrowAction(tomorrowActionMap)
                        .highlights(aiResult.getHighlights())
                        .challenges(aiResult.getChallenges())
                        .modelVersion("diary-v2")
                        .build())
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
            diaryEmbedding.setModelVersion(response.getModelVersion() != null ? response.getModelVersion() : "voyage-3");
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
