package com.dailylog.api.domains.auth.application.service;

import com.dailylog.api.domains.auth.application.port.in.AuthUseCase;
import com.dailylog.api.domains.auth.application.port.out.UserPort;
import com.dailylog.api.domains.auth.application.port.out.CommonCodePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    private final UserPort userPort;
    private final CommonCodePort commonCodePort;

    // TODO: Implement use case methods
}
