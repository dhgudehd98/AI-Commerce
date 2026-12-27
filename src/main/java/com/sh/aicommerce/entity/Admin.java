package com.sh.aicommerce.entity;

import com.sh.aicommerce.enums.admin.AdminStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String pwd;

    @Column(nullable = false)
    private String adminName;

    @Column(nullable = false)
    private String department;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminStatus status;

    @Column(nullable = false)
    private LocalDateTime passwordChangedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Admin(String pwd, String adminName, String department,
                 String email, String phone, AdminStatus status) {
        this.pwd = pwd;
        this.adminName = adminName;
        this.department = department;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.createdAt = LocalDateTime.now();
        this.passwordChangedAt = createdAt;
    }

    public void changePassword(String pwd) {
        this.pwd = pwd;
        this.passwordChangedAt = LocalDateTime.now();
    }
}
