package com.sh.aicommerce.entity;


import com.sh.aicommerce.batch.recommendation.dto.BrandCategory;
import com.sh.aicommerce.enums.product.ProductCategory;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "user_recommendation_profile",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_recommendation_profile_batch_member",
                columnNames = {"batch_id", "member_id"}
        )
)
public class MemberInterest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_interest_id")
    private Long id;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false)
    private ProductCategory category;

    @Column(name = "brand_id")
    private Long brandId;

    public static MemberInterest create(
            Long batchId,
            Long memberId,
            BrandCategory brandCategory

    ) {
        MemberInterest interest = new MemberInterest();
        interest.batchId = batchId;
        interest.memberId = memberId;
        interest.category = brandCategory.category();
        interest.brandId = brandCategory.brandId();
        return interest;
    }
}