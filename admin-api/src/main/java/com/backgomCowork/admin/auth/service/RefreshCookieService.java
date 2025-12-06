package com.backgomCowork.admin.auth.service;

import com.backgomCowork.admin.config.AppProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshCookieService {
    private final AppProperties props;

    public Optional<String> readRefreshToken(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return Optional.empty();
        String name = props.getJwt().getRefreshCookie().getName();
        return Arrays.stream(cookies)
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    public ResponseCookie buildRefreshCookie(String rawToken, long maxAgeSeconds) {
        var c = props.getJwt().getRefreshCookie();
        return ResponseCookie.from(c.getName(), rawToken)
                .httpOnly(true)
                .secure(c.isSecure())
                .path(c.getPath())
                .sameSite(c.getSameSite())
                .maxAge(maxAgeSeconds)
                .build();
    }

    public ResponseCookie clearRefreshCookie() {
        var c = props.getJwt().getRefreshCookie();
        return ResponseCookie.from(c.getName(), "")
                .httpOnly(true)
                .secure(c.isSecure())
                .path(c.getPath())
                .sameSite(c.getSameSite())
                .maxAge(0)
                .build();
    }
}
