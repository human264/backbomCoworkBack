package com.backgomCowork.admin.security;


import com.backgomCowork.admin.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtService {
    private final AppProperties.Jwt jwt;
    private final SecretKey key;

    public JwtService(AppProperties props) {
        this.jwt = props.getJwt();
        var secret = jwt.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("APP_JWT_SECRET must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(UUID adminId, String email) {
        var now = Instant.now();
        var exp = now.plus(jwt.getAccessTtl());
        return Jwts.builder()
                .setIssuer(jwt.getIssuer())
                .setSubject(adminId.toString())
                .claim("typ", "access")
                .claim("email", email)
                .claim("roles", new String[]{"ADMIN"})
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String createRefreshToken(UUID adminId, String email, UUID refreshId) {
        var now = Instant.now();
        var exp = now.plus(jwt.getRefreshTtl());
        return Jwts.builder()
                .setIssuer(jwt.getIssuer())
                .setSubject(adminId.toString())
                .claim("typ", "refresh")
                .claim("email", email)
                .claim("rid", refreshId.toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseAndValidate(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .requireIssuer(jwt.getIssuer())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims parseAccess(String token) {
        var c = parseAndValidate(token);
        if (!"access".equals(c.get("typ", String.class))) throw new JwtException("Not access token");
        return c;
    }

    public Claims parseRefresh(String token) {
        var c = parseAndValidate(token);
        if (!"refresh".equals(c.get("typ", String.class))) throw new JwtException("Not refresh token");
        return c;
    }
}
