package com.dailylog.api.domains.auth.application.port.in;

import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;

public interface RegisterUserUseCase {
    AuthResponse.Register register(RegisterUserCommand command);
}
