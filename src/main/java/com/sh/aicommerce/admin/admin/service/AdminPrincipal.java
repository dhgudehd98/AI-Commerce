package com.sh.aicommerce.admin.admin.service;

import com.sh.aicommerce.entity.Admin;
import com.sh.aicommerce.enums.admin.AdminStatus;
import lombok.Getter;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

@Getter
public final class AdminPrincipal extends User {
    private final Long id;
    private final String adminName;

    public AdminPrincipal(Admin admin) {
        super(admin.getEmail(), admin.getPwd(), admin.getStatus() == AdminStatus.ACTIVE,
                true, true, true, AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        this.id = admin.getId();
        this.adminName = admin.getAdminName();
    }
}
