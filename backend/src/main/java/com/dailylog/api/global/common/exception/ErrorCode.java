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
    AUTH_INVALID_PASSWORD("AUTH_005", "Invalid password", 401),

    // JWT
    JWT_TOKEN_INVALID("JWT_001", "유효하지 않은 JWT 토큰입니다", 401),
    JWT_TOKEN_EXPIRED("JWT_002", "만료된 JWT 토큰입니다", 401),
    JWT_TOKEN_CREATION_FAILED("JWT_003", "JWT 토큰 생성에 실패했습니다", 500),
    JWT_SIGNATURE_INVALID("JWT_004", "JWT 서명이 유효하지 않습니다", 401),

    // User
    USER_NOT_FOUND("USER_001", "User not found", 404),
    USER_ALREADY_EXISTS("USER_002", "User already exists", 409),
    USER_DISABLED("USER_003", "User disabled", 403),
    SAME_AS_OLD_PASSWORD("USER_005", "새로운 비밀번호가 현재 비밀번호와 같습니다", 400),

    // Password Reset
    VERIFYING_CODE_INVALID("AUTH_006", "인증코드가 일치하지 않습니다", 401),
    INVALID_RESET_TOKEN("AUTH_007", "비밀번호 재설정 토큰이 일치하지 않습니다", 401),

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
    RATE_LIMIT_EXCEEDED("SYS_002", "Rate limit exceeded", 429),
    INVALID_INPUT("SYS_003", "Invalid input", 400);

    private final String code;
    private final String message;
    private final int httpStatus;
}
