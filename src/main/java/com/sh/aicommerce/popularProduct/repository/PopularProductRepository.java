package com.sh.aicommerce.popularProduct.repository;

import com.sh.aicommerce.batch.popular.dto.PopularProductCandidate;
import com.sh.aicommerce.entity.PopularProduct;
import com.sh.aicommerce.recommendation.dto.RecommendationProductProjection;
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

    @Query(value = """
    SELECT
        pp.product_id AS productId,
        v.product_variant_id AS variantId,
        v.variant_name AS variantName,
        b.brand_id AS brandId,
        b.brand_name AS brandName,
        v.price AS price,

        ROW_NUMBER() OVER (
            ORDER BY pp.purchase_count DESC, pp.product_id ASC
        ) AS ranking,

        (
            SELECT i.image_url
            FROM product_image i
            WHERE i.product_variant_id = v.product_variant_id
            ORDER BY
                (i.image_type = 'THUMBNAIL') DESC,
                i.display_order,
                i.product_image_id
            LIMIT 1
        ) AS imageUrl

    FROM popular_product pp

    JOIN product p
        ON p.product_id = pp.product_id

    JOIN brand b
        ON b.brand_id = p.brand_id

    JOIN product_variant v
        ON v.product_variant_id = (
            SELECT MIN(pv.product_variant_id)
            FROM product_variant pv
            WHERE pv.product_id = pp.product_id
                AND pv.product_variant_status = 'ON_SALE'
        )

    WHERE pp.batch_id = :batchId

    ORDER BY pp.purchase_count DESC, pp.product_id ASC
    LIMIT 10
    """, nativeQuery = true)
    List<RecommendationProductProjection> findPopularProductByBatchId(
            @Param("batchId") Long batchId
    );
}
