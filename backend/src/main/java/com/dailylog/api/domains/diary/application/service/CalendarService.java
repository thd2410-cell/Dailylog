package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CalendarService implements CalendarUseCase {

    private final DiaryPort diaryPort;
    private final DiaryPhotoPort diaryPhotoPort;
    private final TodoItemPort todoItemPort;
    private final ConversationSessionPort sessionPort;
    private final DailyInsightPort dailyInsightPort;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public DiaryResponse.MonthSummary getMonth(UUID userId, String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<ConversationSession> sessions = sessionPort.findByUserIdAndDateRange(userId, from, to);
        List<DiaryResponse.DaySummary> days = new ArrayList<>();

        for (ConversationSession session : sessions) {
            Diary diary = diaryPort.findByUserIdAndSessionId(userId, session.getSessionId()).orElse(null);
            DailyInsight insight = dailyInsightPort.findBySessionId(session.getSessionId()).orElse(null);

            Map<String, Double> wellness = insight != null ? parseJsonMap(insight.getWellnessScoresJson()) : null;
            Map<String, Double> ekman = insight != null ? parseJsonMap(insight.getEkmanEmotionsJson()) : null;

            String dominantEmotion = null;
            if (ekman != null && !ekman.isEmpty()) {
                dominantEmotion = ekman.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(null);
            }

            days.add(DiaryResponse.DaySummary.builder()
                    .date(session.getSessionDate().toString())
                    .hasDiary(diary != null)
                    .title(diary != null ? diary.getTitle() : null)
                    .dominantEmotion(dominantEmotion)
                    .wellnessScores(wellness)
                    .build());
        }

        return DiaryResponse.MonthSummary.builder().days(days).build();
    }

    @Override
    @Transactional(readOnly = true)
    public DiaryResponse.DayDetail getDay(UUID userId, LocalDate date) {
        ConversationSession session = sessionPort.findByUserIdAndSessionDate(userId, date).orElse(null);

        DiaryResponse.Detail diaryDetail = null;
        List<DiaryResponse.PhotoInfo> photos = List.of();
        List<TodoItem> todos = List.of();
        Map<String, Double> wellness = null;
        Map<String, Double> ekman = null;

        if (session != null) {
            Diary diary = diaryPort.findByUserIdAndSessionId(userId, session.getSessionId()).orElse(null);
            if (diary != null) {
                diaryDetail = DiaryResponse.Detail.builder()
                        .diaryId(diary.getDiaryId())
                        .sessionId(diary.getSessionId())
                        .title(diary.getTitle())
                        .body(diary.getBody())
                        .tags(parseJsonList(diary.getTagsJson()))
                        .highlights(parseJsonList(diary.getHighlightsJson()))
                        .challenges(parseJsonList(diary.getChallengesJson()))
                        .createdAt(diary.getCreatedAt())
                        .updatedAt(diary.getUpdatedAt())
                        .build();

                photos = diaryPhotoPort.findByDiaryIdOrderByDisplayOrder(diary.getDiaryId()).stream()
                        .map(p -> DiaryResponse.PhotoInfo.builder()
                                .photoId(p.getPhotoId())
                                .imageUrl(p.getImageUrl())
                                .displayOrder(p.getDisplayOrder())
                                .width(p.getWidth())
                                .height(p.getHeight())
                                .fileSize(p.getFileSize())
                                .build())
                        .toList();
            }

            todos = todoItemPort.findByUserIdAndSessionId(userId, session.getSessionId());

            DailyInsight insight = dailyInsightPort.findBySessionId(session.getSessionId()).orElse(null);
            if (insight != null) {
                wellness = parseJsonMap(insight.getWellnessScoresJson());
                ekman = parseJsonMap(insight.getEkmanEmotionsJson());
            }
        }

        return DiaryResponse.DayDetail.builder()
                .date(date.toString())
                .diary(diaryDetail)
                .photos(photos)
                .todos(todos)
                .wellnessScores(wellness)
                .ekmanEmotions(ekman)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TodoItem> listTodos(UUID userId, LocalDate from, LocalDate to) {
        return todoItemPort.findByUserIdAndDateRange(userId, from, to);
    }

    @Override
    @Transactional
    public TodoItem createTodo(UUID userId, DiaryRequest.CreateTodo request) {
        TodoItem todo = new TodoItem();
        todo.setUserId(userId);
        todo.setContent(request.getContent());
        todo.setDueDate(request.getDueDate() != null ? request.getDueDate().atStartOfDay() : null);
        todoItemPort.save(todo);
        return todo;
    }

    @Override
    @Transactional
    public void updateTodo(UUID userId, Integer todoId, DiaryRequest.UpdateTodo request) {
        TodoItem todo = todoItemPort.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT));
        todo.setContent(request.getContent());
        todo.setDueDate(request.getDueDate() != null ? request.getDueDate().atStartOfDay() : null);
        todoItemPort.update(todo);
    }

    @Override
    @Transactional
    public void deleteTodo(UUID userId, Integer todoId) {
        todoItemPort.findById(todoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INPUT));
        todoItemPort.deleteById(todoId);
    }

    private Map<String, Double> parseJsonMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
