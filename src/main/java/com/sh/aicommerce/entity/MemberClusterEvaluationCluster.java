package com.sh.aicommerce.entity;

import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation.Cluster;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"evaluation_result_id", "cluster_id"}))
public class MemberClusterEvaluationCluster {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluation_result_id")
    private MemberClusterEvaluationResult evaluationResult;
    @Column(nullable = false)
    private int clusterId;
    @Column(nullable = false)
    private int memberCount;
    @Column(nullable = false)
    private double averageSimilarity;
    @Column(nullable = false)
    private double averageLoss;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Integer> categoryDistribution;

    public MemberClusterEvaluationCluster(MemberClusterEvaluationResult evaluationResult, Cluster value) {
        this.evaluationResult = evaluationResult;
        clusterId = value.clusterId();
        memberCount = value.members();
        averageSimilarity = value.averageSimilarity();
        averageLoss = value.averageLoss();
        categoryDistribution = Map.copyOf(value.categoryMembers());
    }
}
