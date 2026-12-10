//package com.sh.aicommerce.cluster.repository;
//
//import com.sh.aicommerce.batch.recommendation.dto.MemberBehaviorVector;
//import com.sh.aicommerce.entity.MemberClusterAssignment;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Repository
//public interface MemberClusterAssignmentRepository extends JpaRepository<MemberClusterAssignment, Long> {
//
//
//    interface MemberProductBehaviorRow {
//        Long getMemberId();
//        Long getProductId();
//        long getPurchaseCount();
//        long getViewCount();
//    }
//
//    @Query(value = """
//    SELECT signals.member_id AS memberId,
//           signals.product_id AS productId,
//           SUM(signals.purchase_count) AS purchaseCount,
//           SUM(signals.view_count) AS viewCount
//    FROM (
//        SELECT o.member_id, pv.product_id,
//               COUNT(oi.order_item_id) AS purchase_count,
//               0 AS view_count
//        FROM order_item oi
//        JOIN orders o ON o.order_id = oi.order_id
//        JOIN payment p ON p.order_id = o.order_id
//        JOIN product_option po ON po.product_option_id = oi.product_option_id
//        JOIN product_variant pv ON pv.product_variant_id = po.product_variant_id
//        WHERE o.member_id IN (:memberIds)
//          AND p.status = 'PAID'
//          AND o.status NOT IN ('CANCELED', 'REFUNDED')
//          AND p.paid_at >= :fromAt
//          AND p.paid_at < :toAt
//        GROUP BY o.member_id, pv.product_id
//
//        UNION ALL
//
//        SELECT e.member_id, pv.product_id,
//               0 AS purchase_count,
//               COUNT(*) AS view_count
//        FROM member_behavior_event e
//        JOIN product_variant pv ON pv.product_variant_id = e.variant_id
//        WHERE e.member_id IN (:memberIds)
//          AND e.event_type = 'PRODUCT_VIEW'
//          AND e.occurred_at >= :fromAt
//          AND e.occurred_at < :toAt
//        GROUP BY e.member_id, pv.product_id
//    ) signals
//    GROUP BY signals.member_id, signals.product_id
//    """, nativeQuery = true)
//    List<MemberProductBehaviorRow> findMemberProductBehaviors(
//            @Param("fromAt") LocalDateTime fromAt,
//            @Param("toAt") LocalDateTime toAt,
//            @Param("memberIds") List<Long> memberIds
//    );
//
//}
