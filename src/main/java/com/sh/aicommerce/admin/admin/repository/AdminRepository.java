package com.sh.aicommerce.admin.admin.repository;

import com.sh.aicommerce.entity.Admin;
import com.sh.aicommerce.enums.admin.AdminStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByEmail(String email);

    boolean existsByIdAndEmailAndStatus(Long id, String email, AdminStatus status);

    Optional<Admin> findByIdAndStatus(Long id, AdminStatus status);
}
