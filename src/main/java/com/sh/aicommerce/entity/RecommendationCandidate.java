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

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "recommendation_candidate",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_recommendation_candidate_batch_product",
                columnNames = {"batch_id", "product_id"}
        )
)
public class RecommendationCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recommendation_candidate_id")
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

    @Column(name = "score", nullable = false)
    private long score;

    public static RecommendationCandidate create(
            Long batchId, Long productId, ProductCategory category, Long brandId, long score
    ) {
        RecommendationCandidate candidate = new RecommendationCandidate();
        candidate.batchId = batchId;
        candidate.productId = productId;
        candidate.category = category;
        candidate.brandId = brandId;
        candidate.score = score;
        return candidate;
    }
}
