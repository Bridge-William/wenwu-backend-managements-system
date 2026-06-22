package com.wenwu.admin.common.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一响应体
 * 所有 REST API 统一返回此格式
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private int code;
    private String message;
    private T data;
    private String timestamp;

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data, now());
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, now());
    }

    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null, now());
    }

    public static <T> Result<T> forbidden(String message) {
        return new Result<>(403, message, null, now());
    }

    public static <T> Result<T> notFound(String message) {
        return new Result<>(404, message, null, now());
    }

    public static <T> Result<T> conflict(String message) {
        return new Result<>(409, message, null, now());
    }

    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
