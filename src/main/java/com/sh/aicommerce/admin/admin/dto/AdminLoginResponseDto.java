package com.sh.aicommerce.admin.admin.dto;

import com.sh.aicommerce.admin.admin.service.AdminPrincipal;

public record AdminLoginResponseDto(String email, String adminName) {
    public static AdminLoginResponseDto from(AdminPrincipal principal) {
        return new AdminLoginResponseDto(principal.getUsername(), principal.getAdminName());
    }
}
