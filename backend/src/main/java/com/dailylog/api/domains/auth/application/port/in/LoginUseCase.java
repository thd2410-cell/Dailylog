package com.dailylog.api.domains.auth.application.port.in;

import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;

public interface LoginUseCase {
    AuthResponse.Login login(String username, String password);
}

