package com.dailylog.global.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    // ========== JWT 관련 (JWT_xxx) ==========
    JWT_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "JWT_001", "유효하지 않은 JWT 토큰입니다"),
    JWT_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "JWT_002", "만료된 JWT 토큰입니다"),
    JWT_TOKEN_CREATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "JWT_003", "JWT 토큰 생성에 실패했습니다"),
    JWT_TOKEN_SIGNATURE_INVALID(HttpStatus.UNAUTHORIZED, "JWT_004", "JWT 서명이 유효하지 않습니다"),

    // ========== 사용자 관련 (USER_xxx) ==========
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_001", "사용자를 찾을 수 없습니다"),
    USER_ALREADY_EXISTS(HttpStatus.CONFLICT, "USER_002", "이미 존재하는 사용자입니다"),
    USER_DISABLED(HttpStatus.FORBIDDEN, "USER_003", "비활성화된 사용자입니다"),
    USER_LOCKED(HttpStatus.FORBIDDEN, "USER_004", "잠긴 계정입니다"),

    // ========== 인증/인가 관련 (AUTH_xxx) ==========
    AUTHENTICATION_FAILED(HttpStatus.UNAUTHORIZED, "AUTH_001", "인증에 실패했습니다"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_002", "권한이 없습니다"),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "AUTH_003", "비밀번호가 일치하지 않습니다"),

    // ========== 메시지 관련 (MSG_xxx) ==========
    MESSAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "MSG_001", "메시지를 찾을 수 없습니다"),
    MESSAGE_SEND_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "MSG_002", "메시지 전송에 실패했습니다"),

    // ========== 채팅방 관련 (ROOM_xxx) ==========
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "ROOM_001", "채팅방을 찾을 수 없습니다"),
    ROOM_ALREADY_EXISTS(HttpStatus.CONFLICT, "ROOM_002", "이미 존재하는 채팅방입니다"),
    ROOM_ACCESS_DENIED(HttpStatus.FORBIDDEN, "ROOM_003", "채팅방 접근 권한이 없습니다"),

    // ========== 파일 관련 (FILE_xxx) ==========
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_001", "파일 업로드에 실패했습니다"),
    FILE_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "FILE_002", "파일 크기가 제한을 초과했습니다"),
    INVALID_FILE_TYPE(HttpStatus.BAD_REQUEST, "FILE_003", "지원하지 않는 파일 형식입니다"),

    // ========== 입력 검증 관련 (INPUT_xxx) ==========
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "INPUT_001", "잘못된 입력입니다"),
    MISSING_PARAMETER(HttpStatus.BAD_REQUEST, "INPUT_002", "필수 파라미터가 누락되었습니다"),
    INVALID_EMAIL_FORMAT(HttpStatus.BAD_REQUEST, "INPUT_003", "이메일 형식이 올바르지 않습니다"),

    // ========== 공통 에러 (COMMON_xxx) ==========
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_001", "내부 서버 오류가 발생했습니다"),
    DATABASE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_002", "데이터베이스 오류가 발생했습니다"),
    EXTERNAL_API_ERROR(HttpStatus.BAD_GATEWAY, "COMMON_003", "외부 API 호출에 실패했습니다"),
    UTILITY_CLASS_INSTANTIATION(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_004", "유틸리티 클래스는 인스턴스화할 수 없습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;

    private ErrorCode(HttpStatus httpStatus, String code, String message) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
