package com.dailylog.api.domains.auth.application.port.in.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterUserCommand {
    private final String email;
    private final String username;
    private final String password;
    private final String nickname;
}
