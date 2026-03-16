package com.dailylog.global.error;

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    //
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    // 예외 발생 지점에서 보낸 메세지를 사용하는 생성자
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return this.errorCode;
    }
}
