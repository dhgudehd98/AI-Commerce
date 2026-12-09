package com.sh.aicommerce.memberInterest.repository;

import com.sh.aicommerce.batch.recommendation.dto.BehaviorRecord;
import com.sh.aicommerce.batch.recommendation.dto.PurchaseRecord;
import com.sh.aicommerce.entity.MemberInterest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MemberInterestRepository extends JpaRepository<MemberInterest, Long> {

    @Query(value = """
        SELECT active.member_id
        FROM (
            SELECT o.member_id
            FROM orders o
            JOIN payment p ON p.order_id = o.order_id
            WHERE p.status = 'PAID'
              AND o.status NOT IN ('CANCELED', 'REFUNDED')
              AND p.paid_at >= :fromAt
              AND p.paid_at < :toAt
              AND o.member_id > :lastMemberId

            UNION

            SELECT e.member_id
            FROM member_behavior_event e
            WHERE e.event_type IN ('PRODUCT_SEARCH', 'PRODUCT_VIEW')
              AND e.occurred_at >= :fromAt
              AND e.occurred_at < :toAt
              AND e.member_id > :lastMemberId
        ) active
        ORDER BY active.member_id
        LIMIT :pageSize
        """, nativeQuery = true)
    List<Long> findActiveMemberInPurchaseAndBehaviorEvent(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt,
            @Param("pageSize") int pageSize,
            @Param("lastMemberId") Long lastMemberId
    );

    /**
     * 쿼리로 날려보면
     * select *
     * from Orders o
     * join o.payment p on o.payment_id = p.paymentId
     * where o.memberId In (memberIds) 이런식으로 구성이 되어야하는데 brandId에 대한 부분을 뽑기 위해서는 OrderItem -> ProductOption -> ProductVariant -> Product -> Brand_id에 대한 부분 이렇게 가야될거 같은데
     *
     * - 할 수는 있는데 select 쪽에서 뽑아 놓는게 문제네
     */


    @Query("""
        select new com.sh.aicommerce.batch.recommendation.dto.PurchaseRecord(
            m.id,
            b.id,
            product.productCategory
        )
        from OrderItem item
        join item.order o
        join o.member m
        join o.payment payment
        join item.productOption opt
        join opt.productVariant variant
        join variant.product product
        join product.brand b
        where m.id in :memberIds
          and payment.status = 'PAID'
          and o.status not in (
              com.sh.aicommerce.enums.order.OrderStatus.CANCELED,
              com.sh.aicommerce.enums.order.OrderStatus.REFUNDED
          )
          and payment.paidAt >= :fromAt
          and payment.paidAt < :toAt
        """)
    List<PurchaseRecord> findPurchaseRecordInMemberId(LocalDateTime fromAt, LocalDateTime toAt, List<Long> memberIds);

    @Query("""
    select new com.sh.aicommerce.batch.recommendation.dto.BehaviorRecord(
        mbe.eventType,
        product.productCategory,
        m.id,
        variant.id,
        brand.id,
        mbe.keyword
    )
      from MemberBehaviorEvent mbe
      join Member m on m.id = mbe.memberId
      left join ProductVariant variant on variant.id = mbe.variantId
      left join variant.product product
      left join product.brand brand
      where mbe.memberId in :memberIds
                and mbe.occurredAt >= :fromAt
                and mbe.occurredAt < :toAt
    """)
    List<BehaviorRecord> findEventRecordMemberId(LocalDateTime fromAt, LocalDateTime toAt, List<Long> memberIds);
}