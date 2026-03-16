package com.dailylog.api.global.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Auth
    AUTH_INVALID_CREDENTIALS("AUTH_001", "Invalid credentials", 401),
    AUTH_DUPLICATE_USERNAME("AUTH_002", "Username already exists", 409),
    AUTH_TOKEN_EXPIRED("AUTH_003", "Token expired", 401),
    AUTH_UNAUTHORIZED("AUTH_004", "Unauthorized", 401),

    // Checkin
    CHECKIN_SESSION_NOT_FOUND("CHECKIN_001", "Session not found", 404),
    CHECKIN_ALREADY_COMPLETED("CHECKIN_002", "Session already completed", 400),
    CHECKIN_RATE_LIMIT("CHECKIN_003", "Daily checkin limit exceeded", 429),

    // Diary
    DIARY_NOT_FOUND("DIARY_001", "Diary not found", 404),

    // Recommendation
    REC_NOT_FOUND("REC_001", "Recommendation not found", 404),

    // Common
    INTERNAL_ERROR("SYS_001", "Internal server error", 500),
    RATE_LIMIT_EXCEEDED("SYS_002", "Rate limit exceeded", 429);

    private final String code;
    private final String message;
    private final int httpStatus;
}
