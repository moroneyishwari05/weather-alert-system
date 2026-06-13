package com.example.weather.dto;

import java.time.LocalDateTime;

public class ApiError {

    private String code;
    private String message;
    private LocalDateTime timestamp;

    public ApiError(String code, String message, LocalDateTime timestamp) {
        this.code = code;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
