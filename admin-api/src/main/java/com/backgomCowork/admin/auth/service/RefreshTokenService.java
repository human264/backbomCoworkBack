package com.backgomCowork.admin.auth.service;

import com.backgomCowork.admin.config.AppProperties;
import com.backgomCowork.admin.repo.RefreshTokenRepository;
import com.backgomCowork.admin.security.JwtService;
import com.backgomCowork.core.domain.AdminUser;
import com.backgomCowork.core.domain.RefreshToken;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final AppProperties props;
    private final JwtService jwtService;
    private final RefreshTokenRepository repo;   // 🔥 여기

    public record Issued(String rawToken, UUID refreshId, long maxAgeSeconds) {}
    public record Rotated(String newRawToken, AdminUser admin, long maxAgeSeconds) {}

    public Issued issue(AdminUser admin, HttpServletRequest req) {
        var now = Instant.now();
        var refreshId = UUID.randomUUID();
        var raw = jwtService.createRefreshToken(admin.getId(), admin.getEmail(), refreshId);

        var token = RefreshToken.builder()
                .id(refreshId)
                .admin(admin)
                .tokenHash(sha256(raw))
                .createdAt(now)
                .expiresAt(now.plus(props.getJwt().getRefreshTtl()))
                .revokedAt(null)
                .replacedBy(null)
                .userAgent(req.getHeader("User-Agent"))
                .ip(extractIp(req))
                .build();

        repo.save(token);   // 🔥 이제 정상 동작
        return new Issued(raw, refreshId, props.getJwt().getRefreshTtl().toSeconds());
    }

    @Transactional
    public Rotated rotateOrThrow(String rawRefreshToken, HttpServletRequest req) {
        var now = Instant.now();

        try {
            jwtService.parseRefresh(rawRefreshToken);
        } catch (JwtException e) {
            throw new Unauthorized("Invalid refresh token");
        }

        var token = repo.findByTokenHash(sha256(rawRefreshToken))
                .orElseThrow(() -> new Unauthorized("Refresh token not found"));

        if (token.isExpired(now)) {
            token.setRevokedAt(now);
            repo.save(token);
            throw new Unauthorized("Refresh token expired");
        }

        if (token.isRevoked()) {
            throw new Unauthorized("Refresh token already used (possible replay)");
        }

        var admin = token.getAdmin();
        if (admin == null || !admin.isEnabled()) throw new Unauthorized("Admin disabled");

        var issued = issue(admin, req);
        token.setRevokedAt(now);
        token.setReplacedBy(issued.refreshId());
        repo.save(token);

        return new Rotated(issued.rawToken(), admin, issued.maxAgeSeconds());
    }

    @Transactional
    public void revokeIfExists(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) return;
        var now = Instant.now();
        repo.findByTokenHash(sha256(rawRefreshToken)).ifPresent(t -> {
            if (!t.isRevoked()) {
                t.setRevokedAt(now);
                repo.save(t);
            }
        });
    }

    private static String sha256(String raw) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            var bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String extractIp(HttpServletRequest req) {
        var fwd = req.getHeader("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) return fwd.split(",")[0].trim();
        return req.getRemoteAddr();
    }

    public static class Unauthorized extends RuntimeException {
        public Unauthorized(String msg) { super(msg); }
    }
}