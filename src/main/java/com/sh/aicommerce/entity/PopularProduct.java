package com.sh.aicommerce.entity;

import com.sh.aicommerce.enums.product.ProductCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "popular_product",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_popular_product_batch_product",
                columnNames = {"batch_id", "product_id"}
        )
)
public class PopularProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "popular_product_id")
    private Long id;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false)
    private ProductCategory category;

    @Column(name = "brand_id", nullable = false)
    private Long brandId;

    // 이전 점수 기반 배치에는 구매 건수가 없다.
    @Column(name = "purchase_count")
    private Long purchaseCount;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt; // 랭킹 집계 시간 기준

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public static PopularProduct create(
            Long batchId, Long productId, ProductCategory category, Long brandId, long purchaseCount, LocalDateTime startedAt
    ) {
        PopularProduct candidate = new PopularProduct();
        candidate.batchId = batchId;
        candidate.productId = productId;
        candidate.category = category;
        candidate.brandId = brandId;
        candidate.purchaseCount = purchaseCount;
        candidate.updatedAt = startedAt;
        candidate.createdAt = LocalDateTime.now();
        return candidate;
    }
}
