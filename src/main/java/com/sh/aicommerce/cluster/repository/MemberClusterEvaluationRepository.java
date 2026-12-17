package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberClusterEvaluationRepository extends JpaRepository<MemberClusterEvaluation, Long> {
    java.util.Optional<MemberClusterEvaluation> findByJobExecutionId(long executionId);
}
