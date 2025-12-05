package com.swift.certauthserver.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final String timestamp;
    private final String path;

    public ApiResponse(boolean success, String message, T data, String path) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now().toString();
        this.path = path;
    }

    public static <T> ApiResponse<T> success(T data, String message, String path) {
        return new ApiResponse<>(true, message, data, path);
    }

    public static <T> ApiResponse<T> success(T data, String path) {
        return success(data, "Operation completed successfully", path);
    }

    public static <T> ApiResponse<T> error(String message, String path) {
        return new ApiResponse<>(false, message, null, path);
    }

    // Getters
    @JsonProperty("success")
    public boolean isSuccess() { return success; }

    @JsonProperty("message")
    public String getMessage() { return message; }

    @JsonProperty("data")
    public T getData() { return data; }

    @JsonProperty("timestamp")
    public String getTimestamp() { return timestamp; }

    @JsonProperty("path")
    public String getPath() { return path; }
}
