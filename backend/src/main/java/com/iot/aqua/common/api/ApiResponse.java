package com.iot.aqua.common.api;

public record ApiResponse<T>(boolean success, String code, String message, T data, String traceId) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "SYS-000", "ok", data, null);
    }
}
