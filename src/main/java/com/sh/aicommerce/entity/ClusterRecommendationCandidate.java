package com.sh.aicommerce.entity;

import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "cluster_recommendation_candidate",
        uniqueConstraints = @UniqueConstraint(name = "uk_cluster_candidate_batch_cluster_product",
                columnNames = {"batch_id", "cluster_id", "product_id"}),
        indexes = @Index(name = "idx_cluster_candidate_ranking", columnList = "batch_id, cluster_id, ranking"))
public class ClusterRecommendationCandidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cluster_recommendation_candidate_id")
    private Long id;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "assignment_batch_id", nullable = false)
    private Long assignmentBatchId;

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(name = "cluster_id", nullable = false)
    private int clusterId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "buyer_count", nullable = false)
    private long buyerCount;

    @Column(name = "member_count", nullable = false)
    private long memberCount;

    // 군집 내 고유 구매자 비율 (0, 1]
    @Column(nullable = false)
    private double score;

    @Column(nullable = false)
    private int ranking;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static ClusterRecommendationCandidate create(
            long batchId, long assignmentBatchId, long modelId,
            int clusterId, long productId, long buyerCount,
            long memberCount, int ranking) {
        if (buyerCount <= 0 || memberCount <= 0 || buyerCount > memberCount) {
            throw new MemberClusterException("구매 회원 수는 1명 이상이고 군집 인원을 초과할 수 없습니다.");
        }
        if (clusterId < 0 || ranking < 1) {
            throw new MemberClusterException("군집 ID 또는 추천 순위가 유효하지 않습니다.");
        }
        var candidate = new ClusterRecommendationCandidate();
        candidate.batchId = batchId;
        candidate.assignmentBatchId = assignmentBatchId;
        candidate.modelId = modelId;
        candidate.clusterId = clusterId;
        candidate.productId = productId;
        candidate.buyerCount = buyerCount;
        candidate.memberCount = memberCount;
        candidate.score = (double) buyerCount / memberCount;
        candidate.ranking = ranking;
        return candidate;
    }
}
