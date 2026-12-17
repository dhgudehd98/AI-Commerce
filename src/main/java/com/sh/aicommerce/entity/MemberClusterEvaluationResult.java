package com.sh.aicommerce.entity;

import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation.Score;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"evaluation_id", "cluster_count"}))
public class MemberClusterEvaluationResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluation_id")
    private MemberClusterEvaluation evaluation;
    @Column(nullable = false)
    private int clusterCount;
    @Column(nullable = false)
    private int successfulRuns;
    @Column(nullable = false)
    private long bestSeed;
    @Column(nullable = false)
    private double cosineLoss;
    private Double reductionPercent;
    private Double silhouetteScore;
    private Double meanAri;
    @Column(nullable = false)
    private int minMembers;
    @Column(nullable = false)
    private int maxMembers;

    public MemberClusterEvaluationResult(MemberClusterEvaluation evaluation, Score value) {
        this.evaluation = evaluation;
        clusterCount = value.k();
        successfulRuns = value.successfulRuns();
        bestSeed = value.bestSeed();
        cosineLoss = value.loss();
        reductionPercent = value.reductionPercent();
        silhouetteScore = value.silhouette();
        meanAri = value.meanAri();
        minMembers = value.minMembers();
        maxMembers = value.maxMembers();
    }
}
