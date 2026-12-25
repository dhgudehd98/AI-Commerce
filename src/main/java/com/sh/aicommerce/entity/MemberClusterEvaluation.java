package com.sh.aicommerce.entity;

import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation.Report;
import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation.Score;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.function.Function;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberClusterEvaluation {
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    public enum Status { RUNNING, COMPLETED, FAILED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private long jobExecutionId;
    @Column(nullable = false)
    private LocalDateTime fromAt;
    @Column(nullable = false)
    private LocalDateTime toAt;
    @Column(nullable = false)
    private String embeddingModel;
    private double purchaseWeight;
    private double halfLifeDays;
    private Long sourceMembers;
    private Integer purchaseCount;
    private Integer memberCount;
    private Integer distinctVectors;
    @Column(name = "min_k")
    private Integer minK;
    @Column(name = "max_k")
    private Integer maxK;
    private Integer trainingRuns;
    @Column(name = "elbow_k")
    private Integer elbowK;
    @Column(name = "best_silhouette_k")
    private Integer bestSilhouetteK;
    @Column(name = "best_ari_k")
    private Integer bestAriK;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16, columnDefinition = "varchar(16)")
    private Status status = Status.RUNNING;
    private String failureType;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now(KST);
    private LocalDateTime completedAt;

    public MemberClusterEvaluation(long executionId, LocalDateTime from, LocalDateTime to,
                                   String model, double purchaseWeight, double halfLifeDays) {
        jobExecutionId = executionId;
        fromAt = from;
        toAt = to;
        embeddingModel = model;
        this.purchaseWeight = purchaseWeight;
        this.halfLifeDays = halfLifeDays;
    }

    public void complete(Report report, long sourceMembers, int purchaseCount) {
        if (status != Status.RUNNING) {
            throw new MemberClusterException("이미 종료된 평가입니다.");
        }
        this.sourceMembers = sourceMembers;
        this.purchaseCount = purchaseCount;
        memberCount = report.members();
        distinctVectors = report.distinctVectors();
        minK = report.scores().get(0).k();
        maxK = report.scores().get(report.scores().size() - 1).k();
        trainingRuns = report.runsPerK();
        elbowK = report.elbowK();
        bestSilhouetteK = bestK(report, Score::silhouette);
        bestAriK = bestK(report, Score::meanAri);
        status = Status.COMPLETED;
        completedAt = LocalDateTime.now(KST);
    }

    private Integer bestK(Report report, Function<Score, Double> metric) {
        return report.scores().stream().filter(score -> metric.apply(score) != null)
                .min(Comparator.comparing(metric, Comparator.reverseOrder()).thenComparingInt(Score::k))
                .map(Score::k).orElse(null);
    }

    public void fail(String type) {
        if (status == Status.RUNNING) {
            status = Status.FAILED;
            failureType = type;
            completedAt = LocalDateTime.now(KST);
        }
    }
}
