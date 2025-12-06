package com.backgomCowork.admin.repo;

import com.backgomCowork.admin.persistence.mapper.RefreshTokenMapper;
import com.backgomCowork.core.domain.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    private final RefreshTokenMapper mapper;

    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return Optional.ofNullable(mapper.findByTokenHash(tokenHash));
    }

    /**
     * 새 토큰 발급(issue) + 회전(rotated) 둘 다 여기로 들어오므로
     * update 후 없으면 insert 하는 upsert 스타일로 구현
     */
    public RefreshToken save(RefreshToken token) {
        int updated = mapper.update(token);
        if (updated == 0) {
            mapper.insert(token);
        }
        return token;
    }
}
