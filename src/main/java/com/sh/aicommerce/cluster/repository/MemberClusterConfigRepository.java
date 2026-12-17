package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MemberClusterConfigRepository extends JpaRepository<MemberClusterConfig, Long> {
    Optional<MemberClusterConfig> findFirstByOrderByIdDesc();
}
