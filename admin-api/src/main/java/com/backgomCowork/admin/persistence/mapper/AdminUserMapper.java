package com.backgomCowork.admin.persistence.mapper;

import com.backgomCowork.core.domain.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AdminUserMapper {
    AdminUser findById(@Param("id") UUID id);
    AdminUser findByEmail(@Param("email") String email);
    int insert(AdminUser admin);
}