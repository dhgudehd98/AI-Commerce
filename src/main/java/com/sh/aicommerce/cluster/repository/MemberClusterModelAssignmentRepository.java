package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterModelAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MemberClusterModelAssignmentRepository extends JpaRepository<MemberClusterModelAssignment, Long> {
    interface AssignmentSource {
        long getAssignmentBatchId();
        long getModelId();
        String getStartedAt();
        long getMemberCount();
        long getModelCount();
        long getInvalidCount();
    }

    // 배정 이력의 batch_id는 재시작 간 유지되는 JobInstance ID다.
    @Query(value = """
            WITH latest AS (
                SELECT i.JOB_INSTANCE_ID AS batch_id, p.PARAMETER_VALUE AS started_at
                FROM BATCH_JOB_INSTANCE i
                JOIN BATCH_JOB_EXECUTION e ON e.JOB_INSTANCE_ID = i.JOB_INSTANCE_ID
                JOIN BATCH_JOB_EXECUTION_PARAMS p ON p.JOB_EXECUTION_ID = e.JOB_EXECUTION_ID
                    AND p.PARAMETER_NAME = 'startedAt'
                WHERE i.JOB_NAME = 'assignMemberClusterJob'
                  AND e.STATUS = 'COMPLETED' AND e.END_TIME IS NOT NULL
                  AND NOT EXISTS (
                      SELECT 1 FROM BATCH_JOB_EXECUTION_PARAMS t
                      WHERE t.JOB_EXECUTION_ID = e.JOB_EXECUTION_ID
                        AND t.PARAMETER_NAME IN ('targetMemberId', 'targetModelId')
                  )
                  AND EXISTS (
                      SELECT 1 FROM member_cluster_model_assignment a
                      WHERE a.batch_id = i.JOB_INSTANCE_ID
                  )
                ORDER BY e.END_TIME DESC, e.JOB_EXECUTION_ID DESC
                LIMIT 1
            )
            SELECT l.batch_id AS assignmentBatchId, l.started_at AS startedAt,
                   MIN(a.model_id) AS modelId, COUNT(DISTINCT a.model_id) AS modelCount,
                   COUNT(*) AS memberCount,
                   SUM(CASE WHEN m.requested_k IS NULL OR a.cluster_id < 0
                            OR a.cluster_id >= m.requested_k THEN 1 ELSE 0 END) AS invalidCount
            FROM latest l
            JOIN member_cluster_model_assignment a ON a.batch_id = l.batch_id
            LEFT JOIN member_cluster_centers m ON m.id = a.model_id
            GROUP BY l.batch_id, l.started_at
            """, nativeQuery = true)
    Optional<AssignmentSource> findLatestCompletedAssignment();
}
