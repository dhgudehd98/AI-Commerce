package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterEvaluationCluster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberClusterEvaluationClusterRepository extends JpaRepository<MemberClusterEvaluationCluster, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "evaluationResult")
    java.util.List<MemberClusterEvaluationCluster> findByEvaluationResultEvaluationIdOrderByClusterId(long evaluationId);
}
