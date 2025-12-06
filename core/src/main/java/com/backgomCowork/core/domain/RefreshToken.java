package com.backgomCowork.core.domain;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    // refresh_tokens.id
    private UUID id;

    // refresh_tokens.admin_id (MyBatis에서 admin.id 로 매핑)
    private AdminUser admin;

    // refresh_tokens.token_hash
    private String tokenHash;

    // refresh_tokens.expires_at
    private Instant expiresAt;

    // refresh_tokens.created_at
    private Instant createdAt;

    // refresh_tokens.revoked_at
    private Instant revokedAt;

    // refresh_tokens.replaced_by
    private UUID replacedBy;

    // refresh_tokens.user_agent
    private String userAgent;

    // refresh_tokens.ip
    private String ip;

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now) {
        return expiresAt.isBefore(now);
    }
}
