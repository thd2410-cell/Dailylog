package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.CalendarUseCase;
import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.application.port.out.TodoItemPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;
import com.dailylog.api.domains.diary.domain.model.TodoItem;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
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
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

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
                    .entryId(diary != null ? diary.getDiaryId().toString() : "")
                    .title(diary != null ? diary.getTitle() : null)
                    .moodVector(Map.of())
                    .dominantEmotion(dominantEmotion)
                    .wellnessMetrics(wellness)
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
        List<DiaryResponse.Detail> diaries = List.of();
        List<DiaryResponse.EventInfo> events = todoItemPort.findByUserIdAndDateRange(userId, date, date).stream()
                .map(this::toEventInfo)
                .toList();
        Map<String, Double> wellness = null;
        Map<String, Double> ekman = null;

        if (session != null) {
            Diary diary = diaryPort.findByUserIdAndSessionId(userId, session.getSessionId()).orElse(null);
            DailyInsight insight = dailyInsightPort.findBySessionId(session.getSessionId()).orElse(null);
            if (diary != null) {
                diaryDetail = toDetail(diary, insight);
                photos = diaryDetail.getPhotos();
                diaries = List.of(diaryDetail);
            }

            if (insight != null) {
                wellness = parseJsonMap(insight.getWellnessScoresJson());
                ekman = parseJsonMap(insight.getEkmanEmotionsJson());
            }
        }

        return DiaryResponse.DayDetail.builder()
                .date(date.toString())
                .diary(diaryDetail)
                .diaries(diaries)
                .events(events)
                .photos(photos)
                .wellnessScores(wellness)
                .ekmanEmotions(ekman)
                .build();
    }

    private DiaryResponse.Detail toDetail(Diary diary, DailyInsight insight) {
        Map<String, Double> ekmanEmotions = insight != null ? parseJsonMap(insight.getEkmanEmotionsJson()) : Map.of();
        Map<String, Double> wellnessMetrics = insight != null ? parseJsonMap(insight.getWellnessScoresJson()) : Map.of();
        String dominantEmotion = ekmanEmotions.isEmpty()
                ? "neutral"
                : ekmanEmotions.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("neutral");
        List<DiaryResponse.PhotoInfo> photos = diaryPhotoPort.findByDiaryIdOrderByDisplayOrder(diary.getDiaryId()).stream()
                .map(this::toPhotoInfo)
                .toList();

        return DiaryResponse.Detail.builder()
                .diaryId(diary.getDiaryId())
                .entryId(String.valueOf(diary.getDiaryId()))
                .sessionId(diary.getSessionId())
                .title(diary.getTitle())
                .body(diary.getBody())
                .content(diary.getBody())
                .tags(parseJsonList(diary.getTagsJson()))
                .moodVector(ekmanEmotions)
                .dominantEmotion(dominantEmotion)
                .ekmanEmotions(ekmanEmotions)
                .wellnessMetrics(wellnessMetrics)
                .selectedAxis(insight != null ? insight.getSelectedAxis() : null)
                .highlights(parseJsonList(diary.getHighlightsJson()))
                .challenges(parseJsonList(diary.getChallengesJson()))
                .tomorrowAction(Map.of())
                .isArchived(false)
                .photos(photos)
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .build();
    }

    private DiaryResponse.PhotoInfo toPhotoInfo(DiaryPhoto photo) {
        return DiaryResponse.PhotoInfo.builder()
                .photoId(photo.getPhotoId())
                .imageUrl(photo.getImageUrl())
                .url(photo.getImageUrl())
                .displayOrder(photo.getDisplayOrder())
                .sortOrder(photo.getDisplayOrder())
                .width(photo.getWidth())
                .height(photo.getHeight())
                .fileSize(photo.getFileSize())
                .uploadedAt(photo.getUploadedAt())
                .createdAt(photo.getUploadedAt())
                .build();
    }

    private DiaryResponse.EventInfo toEventInfo(TodoItem todoItem) {
        OffsetDateTime dueDate = todoItem.getDueDate();
        String dateLocal = dueDate != null ? dueDate.toLocalDate().toString() : "";
        String startTime = dueDate != null ? dueDate.toLocalTime().format(TIME_FORMATTER) : "";

        return DiaryResponse.EventInfo.builder()
                .eventId("todo:" + todoItem.getTodoId())
                .todoId(String.valueOf(todoItem.getTodoId()))
                .dateLocal(dateLocal)
                .title(todoItem.getContent())
                .description("")
                .startTime(startTime)
                .endTime("")
                .source("ai_auto")
                .entryId("")
                .createdAt("")
                .updatedAt(todoItem.getDecisionAt() != null ? todoItem.getDecisionAt().toString() : "")
                .dueDate(dueDate != null ? dueDate.toString() : "")
                .build();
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
