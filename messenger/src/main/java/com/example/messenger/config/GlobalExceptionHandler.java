package com.example.messenger.config;

import com.example.messenger.dto.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

import org.hibernate.ObjectNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ObjectNotFoundException ex) {
        log.warn("Object not found: {} {}", ex.getEntityName(), ex.getIdentifier());

        ErrorResponse error = ErrorResponse.builder()
                .code("NOT_FOUND")
                .message(ex.getMessage())
                .details(Map.of(
                        "objectType", ex.getEntityName(),
                        "objectId", ex.getIdentifier()
                ))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
