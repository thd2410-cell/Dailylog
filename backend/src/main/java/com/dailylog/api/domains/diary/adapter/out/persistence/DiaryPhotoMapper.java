package com.dailylog.api.domains.diary.adapter.out.persistence;

import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import com.dailylog.api.domains.diary.domain.model.DiaryPhoto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface DiaryPhotoMapper extends DiaryPhotoPort {
    @Override
    List<DiaryPhoto> findByDiaryIdOrderByDisplayOrder(Integer diaryId);

    @Override
    Optional<DiaryPhoto> findById(Integer photoId);

    @Override
    void save(DiaryPhoto photo);

    @Override
    void deleteById(Integer photoId);
}
