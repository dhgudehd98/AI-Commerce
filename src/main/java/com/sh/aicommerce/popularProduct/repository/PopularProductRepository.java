package com.sh.aicommerce.popularProduct.repository;

import com.sh.aicommerce.batch.popular.dto.PopularProductCandidate;
import com.sh.aicommerce.entity.PopularProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PopularProductRepository extends JpaRepository<PopularProduct, Long> {

    @Query("""
        select new com.sh.aicommerce.batch.popular.dto.PopularProductCandidate(
            product.id, product.productCategory, product.brand.id, count(item.id)
        )
        from OrderItem item
        join item.order o
        join o.payment payment
        join item.productOption opt
        join opt.productVariant variant
        join variant.product product
        where payment.status = com.sh.aicommerce.enums.payment.PaymentStatus.PAID
          and o.status not in (
              com.sh.aicommerce.enums.order.OrderStatus.CANCELED,
              com.sh.aicommerce.enums.order.OrderStatus.REFUNDED
          )
          and payment.paidAt >= :fromAt
          and payment.paidAt < :toAt
        group by product.id, product.productCategory, product.brand.id
        order by count(item.id) desc, product.id asc
        limit 10
        """)
    List<PopularProductCandidate> findPopularProductLimit10(
            @Param("fromAt") LocalDateTime fromAt,
            @Param("toAt") LocalDateTime toAt
    );
}
