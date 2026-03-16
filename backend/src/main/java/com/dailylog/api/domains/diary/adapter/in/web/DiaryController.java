package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.application.port.in.DiaryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryUseCase diaryUseCase;

    // TODO: Define endpoints
}
