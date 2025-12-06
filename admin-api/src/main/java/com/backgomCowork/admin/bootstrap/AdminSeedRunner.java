package com.backgomCowork.admin.bootstrap;

import com.backgomCowork.admin.repo.AdminUserRepository;      // ✅ 수정
import com.backgomCowork.core.domain.AdminUser;              // ✅ 수정
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AdminSeedRunner implements CommandLineRunner {
    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        String email = Optional.ofNullable(System.getenv("ADMIN_EMAIL")).orElse("admin@example.com");
        String pass  = Optional.ofNullable(System.getenv("ADMIN_PASSWORD")).orElse("admin1234!");

        if (repo.findByEmail(email).isPresent()) return;

        var now = Instant.now();
        var admin = AdminUser.builder()
                .id(UUID.randomUUID())
                .email(email)
                .passwordHash(encoder.encode(pass))
                .enabled(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        repo.save(admin);
        System.out.println("[AdminSeed] created admin: " + email + " / " + pass);
    }
}
