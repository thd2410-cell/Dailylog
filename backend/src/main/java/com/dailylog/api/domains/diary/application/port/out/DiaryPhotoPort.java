package com.dailylog.api.domains.diary.application.port.out;

import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;

import java.util.List;
import java.util.Optional;

public interface DiaryPhotoPort {
    List<DiaryPhoto> findByDiaryIdOrderByDisplayOrder(Integer diaryId);
    Optional<DiaryPhoto> findById(Integer photoId);
    void save(DiaryPhoto photo);
    void update(DiaryPhoto photo);
    void updateDisplayOrder(Integer photoId, Integer displayOrder);
    void deleteById(Integer photoId);
}
