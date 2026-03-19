package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.DiaryUseCase;
import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryService implements DiaryUseCase {

    private final DiaryPort diaryPort;
    private final DiaryPhotoPort diaryPhotoPort;
    private final ConversationSessionPort sessionPort;
    private final DailyInsightPort dailyInsightPort;
    private final ObjectMapper objectMapper;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    @Override
    @Transactional(readOnly = true)
    public DiaryResponse.Detail getToday(UUID userId) {
        LocalDate today = LocalDate.now();
        ConversationSession session = sessionPort.findByUserIdAndSessionDate(userId, today)
                .orElse(null);

        if (session == null) {
            return null;
        }

        Diary diary = diaryPort.findByUserIdAndSessionId(userId, session.getSessionId())
                .orElse(null);

        return diary != null ? toDetail(diary) : null;
    }

    @Override
    @Transactional(readOnly = true)
    public DiaryResponse.Detail getById(UUID userId, Integer diaryId) {
        Diary diary = diaryPort.findById(diaryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));
        return toDetail(diary);
    }

    @Override
    @Transactional
    public DiaryResponse.Detail update(UUID userId, Integer diaryId, DiaryRequest.Update request) {
        Diary diary = diaryPort.findById(diaryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        if (request.getTitle() != null) {
            diary.setTitle(request.getTitle());
        }
        if (request.getBody() != null) {
            diary.setBody(request.getBody());
        }
        if (request.getTags() != null) {
            diary.setTagsJson(toJson(request.getTags()));
        }
        if (request.getHighlights() != null) {
            diary.setHighlightsJson(toJson(request.getHighlights()));
        }
        if (request.getChallenges() != null) {
            diary.setChallengesJson(toJson(request.getChallenges()));
        }
        diaryPort.update(diary);
        return toDetail(diary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiaryResponse.PhotoInfo> getPhotos(Integer diaryId) {
        return diaryPhotoPort.findByDiaryIdOrderByDisplayOrder(diaryId).stream()
                .map(this::toPhotoInfo)
                .toList();
    }

    @Override
    @Transactional
    public DiaryResponse.PhotoInfo uploadPhoto(UUID userId, Integer diaryId, MultipartFile file) {
        diaryPort.findById(diaryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path dirPath = Paths.get(uploadDir);
        Path filePath = dirPath.resolve(filename);

        try {
            Files.createDirectories(dirPath);
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }

        int nextOrder = diaryPhotoPort.findByDiaryIdOrderByDisplayOrder(diaryId).size() + 1;

        DiaryPhoto photo = new DiaryPhoto();
        photo.setDiaryId(diaryId);
        photo.setImageUrl(baseUrl + "/" + filename);
        photo.setDisplayOrder(nextOrder);
        photo.setFileSize(file.getSize());
        diaryPhotoPort.save(photo);

        return toPhotoInfo(photo);
    }

    @Override
    @Transactional
    public void deletePhoto(UUID userId, Integer diaryId, Integer photoId) {
        DiaryPhoto photo = diaryPhotoPort.findById(photoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        // 파일 삭제 시도
        try {
            String filename = photo.getImageUrl().substring(photo.getImageUrl().lastIndexOf('/') + 1);
            Files.deleteIfExists(Paths.get(uploadDir, filename));
        } catch (IOException e) {
            log.warn("사진 파일 삭제 실패: {}", e.getMessage());
        }

        diaryPhotoPort.deleteById(photoId);
    }

    private DiaryResponse.Detail toDetail(Diary diary) {
        DailyInsight insight = dailyInsightPort.findBySessionId(diary.getSessionId()).orElse(null);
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

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private Map<String, Double> parseJsonMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return new LinkedHashMap<>();
        }
    }

    private String toJson(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }
}
