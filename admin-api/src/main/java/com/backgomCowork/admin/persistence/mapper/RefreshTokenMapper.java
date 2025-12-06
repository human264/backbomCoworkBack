package com.backgomCowork.admin.persistence.mapper;

import com.backgomCowork.core.domain.RefreshToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Mapper
public interface RefreshTokenMapper {

    RefreshToken findByTokenHash(@Param("tokenHash") String tokenHash);

    int insert(RefreshToken token);

    int update(RefreshToken token);
}
