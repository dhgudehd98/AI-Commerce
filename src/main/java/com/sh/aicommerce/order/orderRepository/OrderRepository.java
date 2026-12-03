package com.sh.aicommerce.order.orderRepository;

import com.sh.aicommerce.admin.Order.dto.response.AdminOrderTimelineRecord;
import com.sh.aicommerce.admin.Order.dto.response.OrdersListResponseDto;
import com.sh.aicommerce.entity.Orders;
import com.sh.aicommerce.order.dto.OrderDetailResponseDto;
import com.sh.aicommerce.order.dto.OrderListResponseRecord;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface OrderRepository extends JpaRepository<Orders, Long> {

    String CUSTOMER_ORDER_JOINS = """
    from Orders o
    left join o.orderItems item
    left join item.productOption opt
    left join opt.productVariant variant
    left join variant.images thumbnail on thumbnail.imageType = com.sh.aicommerce.enums.product.ProductImageType.THUMBNAIL
        and thumbnail.displayOrder = (
            select min(image.displayOrder)
            from ProductImage image
            where image.productVariant = variant
              and image.imageType = com.sh.aicommerce.enums.product.ProductImageType.THUMBNAIL
        )
    left join o.payment p
    left join o.delivery d
    left join Outbound ob on ob.order = o
    """;

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select o
    from Orders o
    where o.id = :orderId
    and o.member.id = :memberId
    """)
    Optional<Orders> findByMemberIdForUpdate(@Param("memberId") Long memberId, @Param("orderId")Long orderId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select o
    from Orders o
    where o.id =:orderId
    """)
    Optional<Orders> findByIdWithLock(@Param("orderId") Long orderId);

    @Query("""
     select o
     from Orders o
     where o.orderNumber = :orderNumber
     """)
    Optional<Orders> findOrderByOrderNumber(@Param("orderNumber")String orderNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select o
    from Orders o
    where o.orderNumber = :orderNumber
    """)
    Optional<Orders> findOrderByOrderNumberForUpdate(@Param("orderNumber")String orderNumber);


    /** 단일 관계만 함께 조회하고, 보상·원장 등 다건 이력은 별도 조회합니다. */
    @Query("""
    select new com.sh.aicommerce.admin.Order.dto.response.AdminOrderTimelineRecord(
        o, p, pc, oc
    )
    from Orders o
    left join o.payment p
    left join OrderCancellation oc on oc.order = o
    left join PaymentCancellation pc on pc.orderCancellation = oc and pc.payment = p
    where o.id = :orderId
    """)
    Optional<AdminOrderTimelineRecord> findOrderTimeRecordByOrderId(@Param("orderId") Long orderId);
    @Query(value = """
    select new com.sh.aicommerce.admin.Order.dto.response.OrdersListResponseDto(
        o.id, o.orderNumber, m.id, m.memberName, o.totalPrice, o.status,
        p.id, p.status, p.compensationRequired, o.orderedAt
    )
    from Orders o
    join o.member m
    left join o.payment p
    """, countQuery = """
    select count(o)
    from Orders o
    join o.member m
    """)
    Page<OrdersListResponseDto>
    findAllForAdmin(org.springframework.data.domain.Pageable pageable);

    @Query("""
    select new com.sh.aicommerce.order.dto.OrderListResponseRecord(
        o.id, p.paymentKey, o.orderNumber, variant.id, opt.id, item.productNameSnapshot,
        thumbnail.imageUrl, opt.size, o.status, p.status, d.deliveryStatus, o.orderedAt,
        case when oc.id is null and ob.outBoundStatus in (
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.PENDING,
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.ON_HOLD,
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.PICKING,
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.PICKED,
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.PACKING,
            com.sh.aicommerce.wms.outbound.enums.OutboundStatus.PACKED
        ) then true else false end
    )
    """ + CUSTOMER_ORDER_JOINS + """
    left join OrderCancellation oc on oc.order = o
    where o.member.id = :memberId
    and o.status in (
        com.sh.aicommerce.enums.order.OrderStatus.PAID,
        com.sh.aicommerce.enums.order.OrderStatus.DELIVERED,
        com.sh.aicommerce.enums.order.OrderStatus.CANCEL_REQUEST,
        com.sh.aicommerce.enums.order.OrderStatus.CANCELING,
        com.sh.aicommerce.enums.order.OrderStatus.CANCELED,
        com.sh.aicommerce.enums.order.OrderStatus.CANCEL_FAILED
    )
    order by o.orderedAt desc, o.id desc
    """)
    List<OrderListResponseRecord> findOrderListByMemberId(@Param("memberId") Long memberId);
    @Query("""
    select new com.sh.aicommerce.order.dto.OrderDetailResponseDto(
        o, item.id, variant.id, opt.id, item.productNameSnapshot, item.brandNameSnapshot,
        opt.size, thumbnail.imageUrl, item.quantity, item.lineTotalPrice,
        ob.outBoundStatus, d, p, review.id
    )
    """ + CUSTOMER_ORDER_JOINS + """
    left join Review review on review.orderItem = item
    where o.member.id = :memberId and o.orderNumber = :orderNumber
    """)
    Optional<OrderDetailResponseDto> findOrderDetailByOrderNumberAndMemberId(
            @Param("memberId") Long memberId, @Param("orderNumber") String orderNumber);
}
