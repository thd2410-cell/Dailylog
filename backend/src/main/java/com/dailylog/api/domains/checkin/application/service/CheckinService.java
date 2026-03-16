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
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinService implements CheckinUseCase {

    private final ConversationSessionPort sessionPort;
    private final ConversationMessagePort messagePort;
    private final DiaryPort diaryPort;
    private final TodoItemPort todoItemPort;
    private final DailyInsightPort dailyInsightPort;
    private final AiServerClient aiServerClient;
    private final RateLimitService rateLimitService;
    private final ApiMetrics apiMetrics;
    private final ObjectMapper objectMapper;

    private static final int TURN_LIMIT = 7;
    private static final int MIN_SLOTS_FOR_FINISH = 5;
    private static final List<String> SLOTS = List.of(
            "event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection"
    );
    private static final Map<String, String> FALLBACK_QUESTIONS = Map.of(
            "event", "오늘 하루 중 가장 기억에 남는 일은 무엇이었나요?",
            "emotion", "그때 어떤 감정을 느꼈나요?",
            "cause", "그런 감정을 느끼게 된 이유가 있을까요?",
            "highlight", "오늘 하루 중 가장 좋았던 순간은 언제였나요?",
            "challenge", "오늘 어려웠거나 힘들었던 부분이 있었나요?",
            "tomorrow", "내일은 어떤 하루를 보내고 싶으세요?",
            "reflection", "오늘 하루를 돌아보며 한마디 해주세요."
    );

    @Override
    @Transactional
    public CheckinResponse.Start start(UUID userId, CheckinRequest.Start request) {
        LocalDate date = (request.getDateLocal() != null)
                ? LocalDate.parse(request.getDateLocal())
                : LocalDate.now();

        Optional<ConversationSession> existing = sessionPort.findByUserIdAndSessionDate(userId, date);

        if (existing.isPresent()) {
            ConversationSession session = existing.get();
            int turnCount = messagePort.countBySessionId(session.getSessionId()) / 2;
            String status = session.getIsCompleted()
                    ? (diaryPort.findByUserIdAndSessionId(userId, session.getSessionId()).isPresent() ? "generated" : "finished")
                    : "active";

            return CheckinResponse.Start.builder()
                    .sessionId(session.getSessionId())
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
                .sessionDate(date)
                .status("active")
                .turnCount(0)
                .turnLimit(TURN_LIMIT)
                .build();
    }

    @Override
    @Transactional
    public CheckinResponse.NextQuestion next(UUID userId, Integer sessionId) {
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

        AiResponse.CheckinNext aiResponse = aiServerClient.checkinNext(
                AiRequest.CheckinNext.builder()
                        .messages(messageList)
                        .currentSlot(nextSlot)
                        .build()
        );

        String question;
        String slot;
        if (aiResponse != null && aiResponse.getQuestion() != null) {
            question = aiResponse.getQuestion();
            slot = aiResponse.getSlot() != null ? aiResponse.getSlot() : nextSlot;
        } else {
            question = FALLBACK_QUESTIONS.getOrDefault(nextSlot, "오늘 하루는 어땠나요?");
            slot = nextSlot;
        }

        return CheckinResponse.NextQuestion.builder()
                .question(question)
                .slot(slot)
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

        // assistant 질문 메시지 저장 (slot 이름을 question으로)
        String slot = request.getSlot();
        String fallbackQuestion = FALLBACK_QUESTIONS.getOrDefault(slot, slot);

        ConversationMessage assistantMsg = new ConversationMessage();
        assistantMsg.setSessionId(request.getSessionId());
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(fallbackQuestion);
        messagePort.save(assistantMsg);

        // user 답변 메시지 저장
        ConversationMessage userMsg = new ConversationMessage();
        userMsg.setSessionId(request.getSessionId());
        userMsg.setRole("user");
        userMsg.setContent(request.getContent());
        messagePort.save(userMsg);

        // 슬롯 상태 업데이트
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

        return CheckinResponse.Answer.builder()
                .nextSlot(nextSlot)
                .slotStatus(slotStatus)
                .filledSlots(filledCount)
                .sessionCompleted(completed)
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

        RateLimitService.RateLimitResult rateLimit = rateLimitService.check(userId, RateLimitService.LimitKey.DIARY_GENERATE);
        if (!rateLimit.isAllowed()) {
            apiMetrics.recordRateLimitHit("DIARY_GENERATE");
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }

        // 세션 완료 처리
        session.setIsCompleted(true);
        sessionPort.update(session);

        // AI 일기 생성 호출
        Map<String, Object> slotsData = new HashMap<>(slotStatus);
        AiResponse.DiaryGenerate aiResult = aiServerClient.diaryGenerate(
                AiRequest.DiaryGenerate.builder().slots(slotsData).build()
        );

        if (aiResult == null) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }

        // Diary 저장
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

        // DailyInsight 저장
        String selectedAxis = aiResult.getSelectedAxis();
        if (selectedAxis == null && aiResult.getWellnessScores() != null) {
            selectedAxis = aiResult.getWellnessScores().entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("AXIS_EMOTIONAL");
        }

        DailyInsight insight = new DailyInsight();
        insight.setSessionId(session.getSessionId());
        insight.setUserId(userId);
        insight.setEkmanEmotionsJson(toJson(aiResult.getEkmanEmotions()));
        insight.setWellnessScoresJson(toJson(aiResult.getWellnessScores()));
        insight.setSelectedAxis(selectedAxis != null ? selectedAxis : "AXIS_EMOTIONAL");
        dailyInsightPort.save(insight);

        // TodoItem 생성 (tomorrowAction에 schedule이 있는 경우)
        if (aiResult.getTomorrowAction() != null && aiResult.getTomorrowAction().isHasSchedule()) {
            TodoItem todo = new TodoItem();
            todo.setUserId(userId);
            todo.setSessionId(session.getSessionId());
            todo.setContent(aiResult.getTomorrowAction().getContent());
            todo.setDueDate(LocalDateTime.from(session.getSessionDate().plusDays(1).atStartOfDay()));
            todoItemPort.save(todo);
        }

        // 비동기 임베딩
        triggerEmbedding(userId, diary.getDiaryId(), diary.getBody());

        return CheckinResponse.Finish.builder()
                .diaryId(diary.getDiaryId())
                .title(diary.getTitle())
                .body(diary.getBody())
                .tags(aiResult.getTags())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CheckinResponse.YesterdayTodos yesterdayTodos(UUID userId) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Optional<ConversationSession> session = sessionPort.findByUserIdAndSessionDate(userId, yesterday);

        if (session.isEmpty()) {
            return CheckinResponse.YesterdayTodos.builder().todos(List.of()).build();
        }

        List<TodoItem> todos = todoItemPort.findByUserIdAndSessionId(userId, session.get().getSessionId());
        return CheckinResponse.YesterdayTodos.builder().todos(todos).build();
    }

    @Async
    protected void triggerEmbedding(UUID userId, Integer diaryId, String text) {
        try {
            aiServerClient.embedEntry(AiRequest.Embed.builder()
                    .userId(userId.toString())
                    .diaryId(diaryId)
                    .text(text)
                    .build());
        } catch (Exception e) {
            log.warn("임베딩 호출 실패 (fire-and-forget): {}", e.getMessage());
        }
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

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
