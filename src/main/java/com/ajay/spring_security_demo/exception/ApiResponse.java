package com.ajay.spring_security_demo.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;
@Data
@Builder
@AllArgsConstructor
@SuppressWarnings("unused")

public class ApiResponse {
    private int statusCode;
    private String message;
    private boolean success;
    private LocalDateTime dateTime;
}
