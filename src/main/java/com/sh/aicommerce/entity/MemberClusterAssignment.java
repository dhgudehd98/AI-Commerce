package com.sh.aicommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "member_cluster_assignment",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_member_cluster_assignment_batch_member",
                columnNames = {"batch_id", "member_id"}
        ),
        indexes = @Index(
                name = "idx_member_cluster_assignment_batch_cluster",
                columnList = "batch_id, cluster_id"
        )
)
public class MemberClusterAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_cluster_assignment_id")
    private Long id;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "cluster_id", nullable = false)
    private int clusterId;

    public static MemberClusterAssignment create(Long batchId, Long memberId, int clusterId) {
        MemberClusterAssignment assignment = new MemberClusterAssignment();
        assignment.batchId = batchId;
        assignment.memberId = memberId;
        assignment.clusterId = clusterId;
        return assignment;
    }
}
