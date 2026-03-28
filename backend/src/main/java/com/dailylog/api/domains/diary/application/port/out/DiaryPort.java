package com.dailylog.api.domains.diary.application.port.out;

import com.dailylog.api.domains.diary.domain.model.Diary;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiaryPort {
    Optional<Diary> findById(Integer diaryId);
    Optional<Diary> findByUserIdAndSessionId(UUID userId, UUID sessionId);
    List<Diary> findByUserIdAndMonth(UUID userId, String month);
    List<Diary> findRecentByUserId(UUID userId, int limit);
    int countByUserId(UUID userId);
    List<Diary> findAll();
    void save(Diary diary);
    void update(Diary diary);
}
