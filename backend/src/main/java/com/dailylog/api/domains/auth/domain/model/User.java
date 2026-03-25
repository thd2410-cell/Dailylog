package com.dailylog.api.domains.auth.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private UUID userId;
    private String email;
    private String username;
    private String passwordHash;
    private String nickname;
    private LocalDate birthDate;
    private String gender;
    private String job;
    private String region;
    private UserRole role;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Boolean notificationsEnabled;
    private LocalTime notificationTime;
    private String timezone;
}
