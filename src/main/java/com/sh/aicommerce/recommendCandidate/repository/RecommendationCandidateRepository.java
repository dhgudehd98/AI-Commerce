package com.sh.aicommerce.recommendCandidate.repository;

import com.sh.aicommerce.batch.recommendation.dto.GenerateProductCandidate;
import com.sh.aicommerce.entity.RecommendationCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RecommendationCandidateRepository extends JpaRepository<RecommendationCandidate, Long> {


    @Query(value = """
    SELECT active.product_id
    FROM (
        SELECT pv.product_id
        FROM order_item oi
        JOIN orders o ON o.order_id = oi.order_id
        JOIN payment p ON p.order_id = o.order_id
        JOIN product_option po ON po.product_option_id = oi.product_option_id
        JOIN product_variant pv ON pv.product_variant_id = po.product_variant_id
        WHERE p.status = 'PAID'
          AND o.status NOT IN ('CANCELED', 'REFUNDED')
          AND p.paid_at >= :fromAt
          AND p.paid_at < :toAt
          AND pv.product_id > :lastProductId

        UNION

        SELECT pv.product_id
        FROM member_behavior_event e
        JOIN product_variant pv ON pv.product_variant_id = e.variant_id
        WHERE e.event_type = 'PRODUCT_VIEW'
          AND e.occurred_at >= :fromAt
          AND e.occurred_at < :toAt
          AND pv.product_id > :lastProductId
    ) active
    ORDER BY active.product_id
    LIMIT :pageSize
    """, nativeQuery = true)
    List<Long> findActiveProductIds(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("pageSize") int pageSize,
            @Param("lastProductId") long lastProductId
    );

    @Query("""
        select new com.sh.aicommerce.batch.recommendation.dto.GenerateProductCandidate(
            product.id,
            product.productCategory,
            product.brand.id,
            (
                select count(item.id)
                from OrderItem item
                join item.order o
                join o.payment payment
                join item.productOption opt
                join opt.productVariant variant
                where variant.product.id = product.id
                  and payment.status = com.sh.aicommerce.enums.payment.PaymentStatus.PAID
                  and o.status not in (
                      com.sh.aicommerce.enums.order.OrderStatus.CANCELED,
                      com.sh.aicommerce.enums.order.OrderStatus.REFUNDED
                  )
                  and payment.paidAt >= :fromAt
                  and payment.paidAt < :toAt
            ),
            (
                select count(e.id)
                from MemberBehaviorEvent e
                join ProductVariant variant on variant.id = e.variantId
                where variant.product.id = product.id
                  and e.eventType = com.sh.aicommerce.enums.behavior.EventType.PRODUCT_VIEW
                  and e.occurredAt >= :fromAt
                  and e.occurredAt < :toAt
            )
        )
        from Product product
        where product.id in :productIds
        order by product.id
        """)
    List<GenerateProductCandidate> findProductCandidate(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("productIds") List<Long> productIds
    );
}
