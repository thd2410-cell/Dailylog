package com.dailylog.api.domains.auth.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {
    USER("일반사용자", 1),
    MANAGER("매니저", 10),
    ADMIN("관리자", 99);

    private final String description;
    private final int level;
}
