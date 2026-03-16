package com.dailylog.api.domains.auth.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class User {
    private UUID userId;
    private String username;
    private String passwordHash;
    private String nickname;
    private String name;
    private LocalDate birthDate;
    private String gender;
    private String job;
    private String region;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
