package com.dailylog.api.domains.auth.application.port.in.command;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class RegisterUserCommand {
    private final String email;
    private final String username;
    private final String password;
    private final String nickname;
    private final String name;
    private final LocalDate birthDate;
    private final String gender;
    private final String job;
    private final String region;
}
