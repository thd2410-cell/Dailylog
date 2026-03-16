package com.dailylog.api.domains.checkin.adapter.in.web;

import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Checkin", description = "체크인 대화 API")
@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinUseCase checkinUseCase;

    // TODO: Define endpoints
}
