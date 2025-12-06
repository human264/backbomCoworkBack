// src/main/java/com/backgomCowork/admin/admin/api/AdminMeController.java
package com.backgomCowork.admin.admin.api;

import com.backgomCowork.admin.common.api.ApiResponse;
import com.backgomCowork.admin.security.AdminPrincipal;
import com.backgomCowork.core.dto.AdminDtos;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminMeController {
    @GetMapping("/me")
    public ApiResponse<AdminDtos.AdminView> me(Authentication auth) {
        var p = (AdminPrincipal) auth.getPrincipal();
        var view = new AdminDtos.AdminView(p.id(), p.email());
        return ApiResponse.success(view,
                "현재 로그인된 관리자 정보입니다.",
                "Current admin info.");
    }
}
