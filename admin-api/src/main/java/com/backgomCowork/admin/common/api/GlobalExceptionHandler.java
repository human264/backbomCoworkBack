// src/main/java/com/backgomCowork/admin/common/api/GlobalExceptionHandler.java
package com.backgomCowork.admin.common.api;

import com.backgomCowork.admin.auth.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<FieldErrorInfo> fields = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> new FieldErrorInfo(
                        fe.getField(),
                        fe.getCode(),
                        fe.getDefaultMessage()
                ))
                .toList();

        var body = ApiResponse.<Void>error(
                ApiErrorCode.VALIDATION_ERROR,
                "Validation failed for " + ex.getBindingResult().getObjectName(),
                fields
        );
        body.setPath(request.getRequestURI());
        body.setTraceId(generateTraceId());

        return ResponseEntity
                .status(ApiErrorCode.VALIDATION_ERROR.getHttpStatus())
                .body(body);
    }

    @ExceptionHandler(RefreshTokenService.Unauthorized.class)
    public ResponseEntity<ApiResponse<Void>> handleRefreshUnauthorized(
            RefreshTokenService.Unauthorized ex,
            HttpServletRequest request) {

        var body = ApiResponse.<Void>error(ApiErrorCode.AUTH_UNAUTHORIZED, ex.getMessage());
        body.setPath(request.getRequestURI());
        body.setTraceId(generateTraceId());

        return ResponseEntity
                .status(ApiErrorCode.AUTH_UNAUTHORIZED.getHttpStatus())
                .body(body);
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ApiResponse<Void>> handleCredentials(
            RuntimeException ex,
            HttpServletRequest request) {

        var body = ApiResponse.<Void>error(ApiErrorCode.AUTH_INVALID_CREDENTIALS, ex.getMessage());
        body.setPath(request.getRequestURI());
        body.setTraceId(generateTraceId());

        return ResponseEntity
                .status(ApiErrorCode.AUTH_INVALID_CREDENTIALS.getHttpStatus())
                .body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        var body = ApiResponse.<Void>error(ApiErrorCode.AUTH_FORBIDDEN, ex.getMessage());
        body.setPath(request.getRequestURI());
        body.setTraceId(generateTraceId());

        return ResponseEntity
                .status(ApiErrorCode.AUTH_FORBIDDEN.getHttpStatus())
                .body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unhandled exception", ex);
        var body = ApiResponse.<Void>error(ApiErrorCode.INTERNAL_ERROR, ex.getMessage());
        body.setPath(request.getRequestURI());
        body.setTraceId(generateTraceId());

        return ResponseEntity
                .status(ApiErrorCode.INTERNAL_ERROR.getHttpStatus())
                .body(body);
    }

    private String generateTraceId() {
        return UUID.randomUUID().toString();
    }
}
