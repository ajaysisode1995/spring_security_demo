package com.ajay.spring_security_demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalApiExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse> handleResourceNotFoundException(ResourceNotFoundException e){
        ApiResponse response=ApiResponse.builder()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .message(e.getMessage())
                .success(false)
                .dateTime(LocalDateTime.now()).build();
        return ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    ResponseEntity<ApiResponse> handleResourceAlreadyExistsException(ResourceAlreadyExistsException e){
        ApiResponse response=ApiResponse
                .builder()
                .statusCode(HttpStatus.CONFLICT.value())
                .message(e.getMessage())
                .success(false)
                .dateTime(LocalDateTime.now()).build();
        return ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse> handleAllExceptions(Exception e){
        ApiResponse response=ApiResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(e.getMessage())
                .success(false)
                .dateTime(LocalDateTime.now()).build();
        return ResponseEntity.badRequest().body(response);
    }
}
