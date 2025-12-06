// src/main/java/com/backgomCowork/admin/auth/api/AdminAuthController.java
package com.backgomCowork.admin.auth.api;

import com.backgomCowork.admin.auth.service.AdminAuthService;
import com.backgomCowork.admin.auth.service.RefreshCookieService;
import com.backgomCowork.admin.auth.service.RefreshTokenService;
import com.backgomCowork.admin.common.api.ApiErrorCode;
import com.backgomCowork.admin.common.api.ApiResponse;
import com.backgomCowork.core.dto.AdminDtos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/auth")
public class AdminAuthController {
    private final AdminAuthService authService;
    private final RefreshCookieService cookieService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminDtos.TokenResponse>> login(
            @Valid @RequestBody AdminDtos.LoginRequest req,
            HttpServletRequest httpReq
    ) {
        var r = authService.login(req, httpReq);
        var body = ApiResponse.success(r.body(),
                "로그인에 성공했습니다.",
                "Login successful.");
        return ResponseEntity.status(ApiErrorCode.OK.getHttpStatus())
                .header(HttpHeaders.SET_COOKIE, r.setCookie())
                .body(body);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AdminDtos.TokenResponse>> refresh(HttpServletRequest httpReq) {
        var raw = cookieService.readRefreshToken(httpReq)
                .orElseThrow(() -> new RefreshTokenService.Unauthorized("No refresh token cookie"));

        var r = authService.refresh(httpReq, raw);
        var body = ApiResponse.success(r.body(),
                "토큰이 갱신되었습니다.",
                "Token refreshed.");
        return ResponseEntity.status(ApiErrorCode.OK.getHttpStatus())
                .header(HttpHeaders.SET_COOKIE, r.setCookie())
                .body(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest httpReq) {
        var raw = cookieService.readRefreshToken(httpReq).orElse(null);
        var r = authService.logout(raw);
        var body = ApiResponse.<Void>success(null,
                "로그아웃 되었습니다.",
                "Logged out.");
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .header(HttpHeaders.SET_COOKIE, r.setCookie())
                .body(body);
    }

}
