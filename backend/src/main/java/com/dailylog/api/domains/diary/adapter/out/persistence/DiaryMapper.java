package com.dailylog.api.domains.diary.adapter.out.persistence;

import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.domain.model.Diary;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface DiaryMapper extends DiaryPort {
    @Override
    Optional<Diary> findById(Integer diaryId);

    @Override
    Optional<Diary> findByUserIdAndSessionId(UUID userId, UUID sessionId);

    @Override
    List<Diary> findByUserIdAndMonth(UUID userId, String month);

    @Override
    List<Diary> findRecentByUserId(UUID userId, int limit);

    @Override
    int countByUserId(UUID userId);

    @Override
    List<Diary> findAll();

    @Override
    void save(Diary diary);

    @Override
    void update(Diary diary);
}
