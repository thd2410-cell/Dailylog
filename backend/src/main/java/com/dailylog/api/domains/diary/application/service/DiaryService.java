package com.dailylog.api.domains.diary.application.service;

import com.dailylog.api.domains.diary.application.port.in.DiaryUseCase;
import com.dailylog.api.domains.diary.application.port.out.DiaryPort;
import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DiaryService implements DiaryUseCase {

    private final DiaryPort diaryPort;
    private final DiaryPhotoPort diaryPhotoPort;

    // TODO: Implement use case methods
}
