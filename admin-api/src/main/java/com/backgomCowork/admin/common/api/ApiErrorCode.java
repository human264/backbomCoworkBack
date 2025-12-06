// src/main/java/com/backgomCowork/admin/common/api/ApiErrorCode.java
package com.backgomCowork.admin.common.api;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ApiErrorCode {

    // 2xx
    OK(HttpStatus.OK, "OK",
            "요청이 성공적으로 처리되었습니다.",
            "Request processed successfully.",
            "ok"),

    // 4xx - 인증/인가
    AUTH_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH.UNAUTHORIZED",
            "인증이 필요합니다.",
            "Authentication required.",
            "auth.unauthorized"),
    AUTH_FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH.FORBIDDEN",
            "접근 권한이 없습니다.",
            "Insufficient permissions.",
            "auth.forbidden"),
    AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "AUTH.INVALID_CREDENTIALS",
            "이메일 또는 비밀번호가 올바르지 않습니다.",
            "Invalid email or password.",
            "auth.invalid.credentials"),
    AUTH_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH.INVALID_TOKEN",
            "토큰이 유효하지 않습니다.",
            "Invalid token.",
            "auth.invalid.token"),
    AUTH_REFRESH_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH.REFRESH_EXPIRED",
            "리프레시 토큰이 만료되었습니다.",
            "Refresh token is expired.",
            "auth.refresh.expired"),

    // 4xx - 요청/리소스
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "REQUEST.VALIDATION_ERROR",
            "요청 값이 올바르지 않습니다.",
            "Request validation failed.",
            "request.validation"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "RESOURCE.NOT_FOUND",
            "요청한 리소스를 찾을 수 없습니다.",
            "Requested resource not found.",
            "resource.not_found"),

    // 5xx
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER.ERROR",
            "서버 내부 오류가 발생했습니다.",
            "Internal server error.",
            "server.error");

    private final HttpStatus httpStatus;
    private final String code;
    private final String messageKo;
    private final String messageEn;
    private final String aiHint;

    ApiErrorCode(HttpStatus httpStatus, String code,
                 String messageKo, String messageEn, String aiHint) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.messageKo = messageKo;
        this.messageEn = messageEn;
        this.aiHint = aiHint;
    }
}
