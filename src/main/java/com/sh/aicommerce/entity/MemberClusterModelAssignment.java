package com.sh.aicommerce.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "member_cluster_model_assignment",
        uniqueConstraints = @UniqueConstraint(name = "uk_cluster_model_batch_member",
                columnNames = {"model_id", "batch_id", "member_id"}),
        indexes = @Index(name = "idx_cluster_model_batch_cluster", columnList = "model_id, batch_id, cluster_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberClusterModelAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "cluster_id", nullable = false)
    private int clusterId;

    public MemberClusterModelAssignment(Long modelId, Long batchId, Long memberId, int clusterId) {
        this.modelId = modelId;
        this.batchId = batchId;
        this.memberId = memberId;
        this.clusterId = clusterId;
    }
}
