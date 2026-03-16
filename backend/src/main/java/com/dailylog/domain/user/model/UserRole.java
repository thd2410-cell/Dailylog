package com.dailylog.domain.user.model;

public enum UserRole {
    USER("일반사용자", 1),
    MANAGER("매니저", 10),
    ADMIN("관리자", 99);

    private final String description;
    private final int level;

    UserRole(String description, int level) {
        this.description = description;
        this.level = level;
    }

    public String getDescription() {
        return this.description;
    }

    public int getLevel() {
        return this.level;
    }
}