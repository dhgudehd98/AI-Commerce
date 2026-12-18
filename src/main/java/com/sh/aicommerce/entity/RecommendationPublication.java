package com.sh.aicommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "recommendation_publication")
public class RecommendationPublication {

    public static final long SINGLETON_ID = 1L;
    public static final long POPULAR_PRODUCT_ID = 2L;
    public static final long CLUSTER_RECOMMENDATION_ID = 3L;

    @Id
    private Long id;

    @Column(name = "active_batch_id", nullable = false)
    private Long activeBatchId;
}
