package com.backgomCowork.core.domain;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUser {

    // admin_users.id
    private UUID id;

    // admin_users.email
    private String email;

    // admin_users.password_hash
    private String passwordHash;

    // admin_users.enabled
    private boolean enabled;

    // admin_users.created_at
    private Instant createdAt;

    // admin_users.updated_at
    private Instant updatedAt;

    /**
     * 새 AdminUser 만들 때 사용할 수 있는 헬퍼 (선택)
     */
    public static AdminUser newAdmin(String email, String encodedPassword) {
        var now = Instant.now();
        return AdminUser.builder()
                .id(UUID.randomUUID())
                .email(email)
                .passwordHash(encodedPassword)
                .enabled(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void touchUpdatedAt() {
        this.updatedAt = Instant.now();
    }
}
