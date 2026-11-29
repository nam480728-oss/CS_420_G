package com.cs420.restaurant.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Khung response chuẩn cho MỌI API REST: {success, message, errorCode, data}.
 * Cả 4 field luôn có mặt, kể cả khi null.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonPropertyOrder({"success", "message", "errorCode", "data"})
public record ApiResponse<T>(boolean success, String message, ErrorCode errorCode, T data) {

    public static final String OK = "OK";

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, OK, null, data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, null, data);
    }

    public static <T> ApiResponse<T> error(ErrorCode code, String message) {
        return new ApiResponse<>(false, message, code, null);
    }
}
