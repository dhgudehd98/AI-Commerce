package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.batch.memberClustering.dto.ClusterCandidateProduct;
import com.sh.aicommerce.entity.ClusterRecommendationCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClusterRecommendationCandidateRepository extends JpaRepository<ClusterRecommendationCandidate, Long> {

    @Query(value = """
        WITH cluster_members AS (
            SELECT
                cluster_id,
                member_id
            FROM member_cluster_model_assignment
            WHERE batch_id = :assignmentBatchId
              AND model_id = :modelId
              AND cluster_id >= 0
        ),
        cluster_size AS (
            SELECT
                cluster_id,
                COUNT(*) AS member_count
            FROM cluster_members
            GROUP BY cluster_id
        ),
        product_purchase AS (
            SELECT
                cm.cluster_id,
                pv.product_id,
                COUNT(DISTINCT cm.member_id) AS buyer_count
            FROM cluster_members cm
            JOIN orders o
                ON o.member_id = cm.member_id
            JOIN payment p
                ON p.order_id = o.order_id
            JOIN order_item oi
                ON oi.order_id = o.order_id
            JOIN product_option po
                ON po.product_option_id = oi.product_option_id
            JOIN product_variant pv
                ON pv.product_variant_id = po.product_variant_id
            WHERE p.status = 'PAID'
              AND o.status NOT IN ('CANCELED', 'REFUNDED')
              AND p.paid_at > :fromAt
              AND p.paid_at < :toAt
            GROUP BY cm.cluster_id, pv.product_id
        ),
        ranked_products AS (
            SELECT
                pp.cluster_id AS clusterId,
                pp.product_id AS productId,
                pp.buyer_count AS buyerCount,
                cs.member_count AS memberCount,
                ROW_NUMBER() OVER (
                    PARTITION BY pp.cluster_id
                    ORDER BY pp.buyer_count DESC, pp.product_id ASC
                ) AS ranking
            FROM product_purchase pp
            JOIN cluster_size cs
                ON cs.cluster_id = pp.cluster_id
        )
        SELECT *
        FROM ranked_products
        WHERE ranking <= :limit
        ORDER BY clusterId, ranking
        """, nativeQuery = true)
    List<ClusterCandidateProduct> findClusterProducts(
            @Param("assignmentBatchId") Long assignmentBatchId,
            @Param("modelId") Long modelId,
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("limit") int limit
    );
}
