package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.auth.application.port.out.LoadUserPort;
import com.dailylog.api.domains.auth.domain.model.User;
import com.dailylog.api.domains.checkin.application.port.out.ConversationSessionPort;
import com.dailylog.api.domains.checkin.domain.model.ConversationSession;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.DiaryUseCase;
import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;
import com.dailylog.api.domains.recommendation.application.port.out.ActivityCatalogPort;
import com.dailylog.api.domains.recommendation.application.port.out.DailyInsightPort;
import com.dailylog.api.domains.recommendation.application.port.out.RecommendationPort;
import com.dailylog.api.domains.recommendation.domain.model.ActivityCatalog;
import com.dailylog.api.domains.recommendation.domain.model.DailyInsight;
import com.dailylog.api.domains.recommendation.domain.model.Recommendation;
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
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.OffsetDateTime;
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
    private final RecommendationPort recommendationPort;
    private final ActivityCatalogPort activityCatalogPort;
    private final LoadUserPort loadUserPort;
    private final ObjectMapper objectMapper;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:http://localhost:8080/uploads}")
    private String baseUrl;

    private static final List<int[]> DEFAULT_PHOTO_LAYOUTS = List.of(
            new int[]{80, 70},
            new int[]{520, 40},
            new int[]{680, 180},
            new int[]{140, 360},
            new int[]{560, 420}
    );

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
        ensureDiaryOwner(userId, diary);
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
        updatePhotoOrders(diaryId, request.getPhotos());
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

        String imageUrl = storeFile(file);
        int nextOrder = diaryPhotoPort.findByDiaryIdOrderByDisplayOrder(diaryId).size() + 1;

        DiaryPhoto photo = new DiaryPhoto();
        photo.setDiaryId(diaryId);
        photo.setImageUrl(imageUrl);
        photo.setDisplayOrder(nextOrder);
        int[] defaultLayout = DEFAULT_PHOTO_LAYOUTS.get((nextOrder - 1) % DEFAULT_PHOTO_LAYOUTS.size());
        photo.setPositionX(defaultLayout[0]);
        photo.setPositionY(defaultLayout[1]);
        photo.setFileSize(file.getSize());
        diaryPhotoPort.save(photo);

        return toPhotoInfo(photo);
    }

    @Override
    @Transactional
    public DiaryResponse.PhotoInfo updatePhoto(UUID userId, Integer diaryId, Integer photoId, MultipartFile file) {
        diaryPort.findById(diaryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        DiaryPhoto photo = diaryPhotoPort.findById(photoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        if (!diaryId.equals(photo.getDiaryId())) {
            throw new BusinessException(ErrorCode.DIARY_NOT_FOUND);
        }

        String oldFilename = extractFilename(photo.getImageUrl());
        String imageUrl = storeFile(file);

        photo.setImageUrl(imageUrl);
        photo.setFileSize(file.getSize());
        photo.setUploadedAt(OffsetDateTime.now());
        diaryPhotoPort.update(photo);

        deleteStoredFile(oldFilename);

        return diaryPhotoPort.findById(photoId)
                .map(this::toPhotoInfo)
                .orElseGet(() -> toPhotoInfo(photo));
    }

    @Override
    @Transactional
    public void deletePhoto(UUID userId, Integer diaryId, Integer photoId) {
        DiaryPhoto photo = diaryPhotoPort.findById(photoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

        if (!diaryId.equals(photo.getDiaryId())) {
            throw new BusinessException(ErrorCode.DIARY_NOT_FOUND);
        }

        deleteStoredFile(extractFilename(photo.getImageUrl()));
        diaryPhotoPort.deleteById(photoId);
    }

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    private String storeFile(MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "파일 크기가 10MB를 초과합니다.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "이미지 파일만 업로드 가능합니다.");
        }
        String originalFilename = file.getOriginalFilename() != null ? Paths.get(file.getOriginalFilename()).getFileName().toString() : "upload.bin";
        String safeFilename = originalFilename.replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
        String filename = UUID.randomUUID() + "_" + safeFilename;
        Path dirPath = Paths.get(uploadDir);
        Path filePath = dirPath.resolve(filename);

        try (InputStream inputStream = file.getInputStream()) {
            Files.createDirectories(dirPath);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            return baseUrl + "/" + filename;
        } catch (IOException e) {
            log.error("사진 파일 저장 실패. uploadDir={}, filePath={}, originalFilename={}, message={}",
                    uploadDir, filePath, file.getOriginalFilename(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private String extractFilename(String imageUrl) {
        return imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
    }

    private void deleteStoredFile(String filename) {
        try {
            Files.deleteIfExists(Paths.get(uploadDir, filename));
        } catch (IOException e) {
            log.warn("사진 파일 삭제 실패: {}", e.getMessage());
        }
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

        // 추천 조회
        DiaryResponse.RecommendationInfo recInfo = null;
        if (diary.getSessionId() != null) {
            Recommendation rec = recommendationPort.findByUserIdAndSessionId(diary.getUserId(), diary.getSessionId())
                    .stream().findFirst().orElse(null);
            if (rec != null) {
                String actTitle = activityCatalogPort.findById(rec.getActivityId())
                        .map(ActivityCatalog::getTitle).orElse("");
                String actDesc = activityCatalogPort.findById(rec.getActivityId())
                        .map(ActivityCatalog::getDescription).orElse("");
                recInfo = DiaryResponse.RecommendationInfo.builder()
                        .recId(rec.getRecId())
                        .activityId(rec.getActivityId())
                        .title(actTitle)
                        .description(actDesc)
                        .selectedAxis(rec.getSelectedAxis())
                        .reasonText(rec.getReasonText())
                        .recommendationMessage(rec.getRecommendationMessage())
                        .build();
            }
        }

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
                .selectedAxis(insight != null && insight.getSelectedAxis() != null ? insight.getSelectedAxis() : "")
                .highlights(parseJsonList(diary.getHighlightsJson()))
                .challenges(parseJsonList(diary.getChallengesJson()))
                .tomorrowAction(Map.of())
                .isArchived(false)
                .photos(photos)
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .activityRecommendation(recInfo)
                .build();
    }

    private DiaryResponse.PhotoInfo toPhotoInfo(DiaryPhoto photo) {
        return DiaryResponse.PhotoInfo.builder()
                .photoId(photo.getPhotoId())
                .imageUrl(photo.getImageUrl())
                .url(photo.getImageUrl())
                .displayOrder(photo.getDisplayOrder())
                .sortOrder(photo.getDisplayOrder())
                .positionX(photo.getPositionX())
                .positionY(photo.getPositionY())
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

    private void updatePhotoOrders(Integer diaryId, List<DiaryRequest.PhotoOrder> photos) {
        if (photos == null || photos.isEmpty()) {
            return;
        }

        for (DiaryRequest.PhotoOrder requestPhoto : photos) {
            if (requestPhoto.getPhotoId() == null || requestPhoto.getDisplayOrder() == null) {
                throw new BusinessException(ErrorCode.INVALID_INPUT);
            }

            DiaryPhoto photo = diaryPhotoPort.findById(requestPhoto.getPhotoId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.DIARY_NOT_FOUND));

            if (!diaryId.equals(photo.getDiaryId())) {
                throw new BusinessException(ErrorCode.DIARY_NOT_FOUND);
            }

            photo.setDisplayOrder(requestPhoto.getDisplayOrder());
            photo.setPositionX(requestPhoto.getPositionX() != null ? requestPhoto.getPositionX() : 0);
            photo.setPositionY(requestPhoto.getPositionY() != null ? requestPhoto.getPositionY() : 0);
            diaryPhotoPort.update(photo);
        }
    }

    private void ensureDiaryOwner(UUID currentUserId, Diary diary) {
        if (diary.getUserId() != null && !diary.getUserId().equals(currentUserId)) {
            User owner = loadUserPort.findById(diary.getUserId()).orElse(null);
            String ownerUsername = owner != null && owner.getUsername() != null
                    ? owner.getUsername()
                    : "알 수 없는 사용자";
            throw new BusinessException(
                    ErrorCode.AUTH_UNAUTHORIZED,
                    "이 일기는 " + ownerUsername + "의 일기입니다. 유저가 적절하지 않습니다. " + ownerUsername + "로 다시 로그인 하세요."
            );
        }
    }
}
