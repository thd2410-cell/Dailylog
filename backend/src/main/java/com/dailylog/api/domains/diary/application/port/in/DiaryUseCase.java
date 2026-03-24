package com.dailylog.api.domains.diary.application.port.in;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DiaryUseCase {
    DiaryResponse.Detail getToday(UUID userId);
    DiaryResponse.Detail getById(UUID userId, Integer diaryId);
    DiaryResponse.Detail update(UUID userId, Integer diaryId, DiaryRequest.Update request);
    List<DiaryResponse.PhotoInfo> getPhotos(Integer diaryId);
    DiaryResponse.PhotoInfo uploadPhoto(UUID userId, Integer diaryId, MultipartFile file);
    DiaryResponse.PhotoInfo updatePhoto(UUID userId, Integer diaryId, Integer photoId, MultipartFile file);
    void deletePhoto(UUID userId, Integer diaryId, Integer photoId);
}
