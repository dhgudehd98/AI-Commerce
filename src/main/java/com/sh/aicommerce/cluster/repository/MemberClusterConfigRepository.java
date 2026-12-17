package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;

public interface MemberClusterConfigRepository extends JpaRepository<MemberClusterConfig, Long> {
    @Query(value = """
            SELECT c.* FROM member_cluster_config c
            JOIN member_cluster_evaluation e ON e.id = c.evaluation_id
            WHERE e.status = 'COMPLETED' AND e.from_at = :fromAt AND e.to_at = :toAt
            ORDER BY c.id DESC LIMIT 1
            """, nativeQuery = true)
    Optional<MemberClusterConfig> latestForWindow(@Param("fromAt") LocalDateTime fromAt,
                                                   @Param("toAt") LocalDateTime toAt);
}
