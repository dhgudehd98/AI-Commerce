package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterEvaluationResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberClusterEvaluationResultRepository extends JpaRepository<MemberClusterEvaluationResult, Long> {
    java.util.List<MemberClusterEvaluationResult> findByEvaluationIdOrderByClusterCount(long evaluationId);
    java.util.Optional<MemberClusterEvaluationResult> findByEvaluationIdAndClusterCount(long evaluationId, int k);
}
