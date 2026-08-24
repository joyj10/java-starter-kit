package com.example.starterkit.common;

import org.springframework.http.HttpStatus;

/**
 * 도메인에서 의도적으로 던지는 예외의 최상위 타입.
 * 상태 코드와 에러 코드를 예외가 직접 들고 있어 핸들러가 분기 없이 처리한다.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public BusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public static BusinessException notFound(String entity, Object id) {
        return new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND",
                "%s(id=%s)를 찾을 수 없습니다.".formatted(entity, id));
    }

    public static BusinessException invalid(String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message);
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(HttpStatus.CONFLICT, "CONFLICT", message);
    }
}
