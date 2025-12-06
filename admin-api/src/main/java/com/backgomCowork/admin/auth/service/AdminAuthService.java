package com.backgomCowork.admin.auth.service;

import com.backgomCowork.admin.config.AppProperties;
import com.backgomCowork.admin.persistence.mapper.AdminUserMapper;
import com.backgomCowork.admin.security.AdminUserDetails;
import com.backgomCowork.admin.security.JwtService;
import com.backgomCowork.core.dto.AdminDtos;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuthService {
    private final AuthenticationManager authManager;
    private final AdminUserMapper adminRepo;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshCookieService refreshCookieService;
    private final AppProperties props;

    public record LoginResult(AdminDtos.TokenResponse body, String setCookie) {}
    public record RefreshResult(AdminDtos.TokenResponse body, String setCookie) {}
    public record LogoutResult(String setCookie) {}

    public LoginResult login(AdminDtos.LoginRequest req, HttpServletRequest httpReq) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );

        var userDetails = (AdminUserDetails) auth.getPrincipal();
        var admin = userDetails.getAdmin();

        var access = jwtService.createAccessToken(admin.getId(), admin.getEmail());
        var issued = refreshTokenService.issue(admin, httpReq);

        var cookie = refreshCookieService.buildRefreshCookie(issued.rawToken(), issued.maxAgeSeconds()).toString();

        var body = new AdminDtos.TokenResponse(
                "Bearer",
                access,
                props.getJwt().getAccessTtl().toSeconds(),
                new AdminDtos.AdminView(admin.getId(), admin.getEmail())
        );
        return new LoginResult(body, cookie);
    }

    public RefreshResult refresh(HttpServletRequest httpReq, String rawRefreshToken) {
        var rotated = refreshTokenService.rotateOrThrow(rawRefreshToken, httpReq);
        var admin = rotated.admin();

        var access = jwtService.createAccessToken(admin.getId(), admin.getEmail());
        var cookie = refreshCookieService.buildRefreshCookie(rotated.newRawToken(), rotated.maxAgeSeconds()).toString();

        var body = new AdminDtos.TokenResponse(
                "Bearer",
                access,
                props.getJwt().getAccessTtl().toSeconds(),
                new AdminDtos.AdminView(admin.getId(), admin.getEmail())
        );
        return new RefreshResult(body, cookie);
    }

    public LogoutResult logout(String rawRefreshToken) {
        refreshTokenService.revokeIfExists(rawRefreshToken);
        return new LogoutResult(refreshCookieService.clearRefreshCookie().toString());
    }
}
