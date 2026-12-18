package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MemberClusterAssignmentRepository extends JpaRepository<MemberClusterAssignment, Long> {

    interface MemberProductSignalRow {
        Long getMemberId();
        Long getProductId();
        Long getOrderItemId();
        LocalDateTime getOccurredAt();
        String getCategory();
    }

    @Query(value = """
            SELECT active.member_id
            FROM (
                SELECT o.member_id
                FROM orders o
                JOIN payment p ON p.order_id = o.order_id
                WHERE o.member_id > :afterId
                  AND p.status = 'PAID'
                  AND o.status NOT IN ('CANCELED', 'REFUNDED')
                  AND p.paid_at > :fromAt AND p.paid_at < :toAt
                UNION
                SELECT w.member_id
                FROM wish_list w
                WHERE w.member_id > :afterId
                  AND w.created_at >= :fromAt AND w.created_at < :toAt
                UNION
                SELECT member_id FROM member_cluster_profile
                WHERE member_id > :afterId AND cluster_id >= 0 AND last_processed_at < :toAt
            ) active
            ORDER BY active.member_id
            LIMIT :pageSize
            """, nativeQuery = true)
    List<Long> findMemberIdsForWindow(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("afterId") long afterId,
            @Param("pageSize") int pageSize
    );

    @Query(value = """
            WITH purchases AS (
                SELECT o.member_id, pv.product_id, oi.order_item_id, MIN(p.paid_at) AS occurred_at
                FROM order_item oi
                JOIN orders o ON o.order_id = oi.order_id
                JOIN payment p ON p.order_id = o.order_id
                JOIN product_option po ON po.product_option_id = oi.product_option_id
                JOIN product_variant pv ON pv.product_variant_id = po.product_variant_id
                WHERE o.member_id IN (:memberIds)
                  AND p.status = 'PAID'
                  AND o.status NOT IN ('CANCELED', 'REFUNDED')
                  AND p.paid_at > :fromAt AND p.paid_at < :toAt
                GROUP BY o.member_id, pv.product_id, oi.order_item_id
            )
            SELECT b.member_id AS memberId, b.product_id AS productId,
                   order_item_id AS orderItemId, occurred_at AS occurredAt, pr.product_sub_category AS category
            FROM purchases b LEFT JOIN product pr ON pr.product_id = b.product_id
            UNION ALL
            SELECT w.member_id, w.product_id, NULL, MAX(w.created_at), NULL
            FROM wish_list w
            WHERE w.member_id IN (:memberIds)
              AND w.created_at >= :fromAt AND w.created_at < :toAt
              AND NOT EXISTS (
                  SELECT 1 FROM purchases p
                  WHERE p.member_id = w.member_id AND p.product_id = w.product_id
              )
            GROUP BY w.member_id, w.product_id
            ORDER BY memberId, productId, occurredAt, orderItemId
            """, nativeQuery = true)
    List<MemberProductSignalRow> findMemberProductSignals(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("memberIds") List<Long> memberIds
    );
}
