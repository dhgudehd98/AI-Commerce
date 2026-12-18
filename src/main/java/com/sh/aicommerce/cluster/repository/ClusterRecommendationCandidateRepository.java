package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.batch.memberClustering.dto.ClusterCandidateProduct;
import com.sh.aicommerce.entity.ClusterRecommendationCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClusterRecommendationCandidateRepository extends JpaRepository<ClusterRecommendationCandidate, Long> {

    List<ClusterRecommendationCandidate> findByBatchIdOrderByClusterIdAscRankingAsc(Long batchId);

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

    interface ActiveCluster {
        Long getActiveBatchId();
        int getClusterId();
    }

    @Query(value = """
        SELECT DISTINCT p.active_batch_id AS activeBatchId, a.cluster_id AS clusterId
        FROM recommendation_publication p
        JOIN cluster_recommendation_candidate c ON c.batch_id = p.active_batch_id
        JOIN member_cluster_model_assignment a
          ON a.batch_id = c.assignment_batch_id
         AND a.model_id = c.model_id
         AND a.cluster_id = c.cluster_id
        WHERE p.id = :publicationId AND a.member_id = :memberId
        """, nativeQuery = true)
    Optional<ActiveCluster> findActiveCluster(@Param("publicationId") long publicationId,
                                              @Param("memberId") Long memberId);

    interface RankedProduct {
        Long getProductId();
        Long getVariantId();
        String getVariantName();
        Long getBrandId();
        String getBrandName();
        Integer getPrice();
        String getImageUrl();
        int getRanking();
    }

    // 상품별로 판매 중인 첫 번째 옵션과 해당 옵션의 대표 이미지를 선택한다.
    @Query(value = """
        SELECT c.product_id AS productId, v.product_variant_id AS variantId,
               v.variant_name AS variantName, b.brand_id AS brandId, b.brand_name AS brandName,
               v.price AS price, c.ranking AS ranking,
               (SELECT i.image_url FROM product_image i
                WHERE i.product_variant_id = v.product_variant_id
                ORDER BY (i.image_type = 'THUMBNAIL') DESC, i.display_order, i.product_image_id
                LIMIT 1) AS imageUrl
        FROM cluster_recommendation_candidate c
        JOIN product p ON p.product_id = c.product_id
        JOIN brand b ON b.brand_id = p.brand_id
        JOIN product_variant v ON v.product_variant_id = (
            SELECT MIN(pv.product_variant_id) FROM product_variant pv
            WHERE pv.product_id = c.product_id AND pv.product_variant_status = 'ON_SALE'
        )
        WHERE c.batch_id = :batchId AND c.cluster_id = :clusterId
        ORDER BY c.ranking
        """, nativeQuery = true)
    List<RankedProduct> findRankedProducts(@Param("batchId") Long batchId, @Param("clusterId") int clusterId);
}
