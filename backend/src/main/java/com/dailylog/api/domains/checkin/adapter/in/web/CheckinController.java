package com.dailylog.api.domains.checkin.adapter.in.web;

import com.dailylog.api.domains.checkin.application.port.in.CheckinUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinUseCase checkinUseCase;

    // TODO: Define endpoints
}
