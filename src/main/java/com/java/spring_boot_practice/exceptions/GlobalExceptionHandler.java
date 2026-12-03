package com.java.spring_boot_practice.exceptions;

import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException.Forbidden;

import com.java.spring_boot_practice.DTOs.ErrorResponse;

import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
        // loi 404 NOT FOUND
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
                ErrorResponse error = ErrorResponse.builder().status(HttpStatus.NOT_FOUND.value())
                                .message(ex.getMessage()).path(request.getRequestURI()).timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        // loi 409 Conflict (duplicate du lieu)
        @ExceptionHandler(DuplicateResourceException.class)
        public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex,
                        HttpServletRequest request) {
                ErrorResponse error = ErrorResponse.builder().status(HttpStatus.CONFLICT.value())
                                .message(ex.getMessage()).path(request.getRequestURI()).timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                        HttpServletRequest request) {
                String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                                .map(err -> err.getField() + ": " + err.getDefaultMessage()).findFirst()
                                .orElse("Invalid input value");

                ErrorResponse error = ErrorResponse.builder().status(HttpStatus.BAD_REQUEST.value())
                                .message(errorMessage).path(request.getRequestURI()).timestamp(LocalDateTime.now())
                                .build();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
                ErrorResponse error = ErrorResponse.builder().status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                                .message("Lỗi hệ thống: " + ex.getMessage()).path(request.getRequestURI())
                                .timestamp(LocalDateTime.now()).build();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex,
                        HttpServletRequest request) {
                ErrorResponse error = ErrorResponse.builder().timestamp(LocalDateTime.now())
                                .status(HttpStatus.CONFLICT.value()) // Trả về 409 Conflict thay vì 500
                                .message("Data integrity violation: duplicate entry or invalid reference.")
                                .path(request.getRequestURI()).build();

                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        @ExceptionHandler(UnauthorizedException.class)
        public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex, HttpServletRequest request) {
                String message = (ex.getMessage() != null && !ex.getMessage().isBlank()) ? ex.getMessage()
                                : "Unauthorized";
                ErrorResponse error = ErrorResponse.builder().timestamp(LocalDateTime.now())
                                .status(HttpStatus.UNAUTHORIZED.value()).message(message).path(request.getRequestURI())
                                .build();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);

        }

        @ExceptionHandler(AuthorizationDeniedException.class)
        public ResponseEntity<ErrorResponse> handleForbidden(AuthorizationDeniedException ex,
                        HttpServletRequest request) {
                String message = (ex.getMessage() != null && !ex.getMessage().isBlank() ? ex.getMessage()
                                : "Forbidden");
                ErrorResponse error = ErrorResponse.builder().timestamp(LocalDateTime.now())
                                .status(HttpStatus.FORBIDDEN.value()).message(message).path(request.getRequestURI())
                                .build();
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);

        }

}
