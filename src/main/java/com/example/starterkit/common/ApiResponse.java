package com.example.starterkit.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 모든 API가 동일한 형태로 응답하도록 감싸는 래퍼.
 * 성공: { "success": true, "data": ... } / 실패: { "success": false, "error": { "code", "message" } }
 *
 * Jackson 3부터 databind는 tools.jackson 패키지로 옮겨졌지만
 * 애노테이션(com.fasterxml.jackson.annotation)은 기존 패키지를 그대로 유지한다.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, null);
    }

    public static ApiResponse<Void> fail(String code, String message) {
        return new ApiResponse<>(false, null, new ErrorBody(code, message));
    }

    public record ErrorBody(String code, String message) {
    }
}
