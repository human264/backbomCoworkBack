package com.backgomCowork.admin.repo;

import com.backgomCowork.admin.persistence.mapper.AdminUserMapper;
import com.backgomCowork.core.domain.AdminUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AdminUserRepository {

    private final AdminUserMapper mapper;

    public Optional<AdminUser> findByEmail(String email) {
        return Optional.ofNullable(mapper.findByEmail(email));
    }

    public Optional<AdminUser> findById(UUID id) {
        return Optional.ofNullable(mapper.findById(id));
    }

    /** 지금은 Seed에서만 새로 넣으니 insert만 해도 충분 */
    public AdminUser save(AdminUser admin) {
        mapper.insert(admin);
        return admin;
    }
}
