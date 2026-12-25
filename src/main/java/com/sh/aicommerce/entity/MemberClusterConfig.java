package com.sh.aicommerce.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberClusterConfig {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long evaluationId;
    @Column(name = "selected_k", nullable = false)
    private int selectedK;
    private long initialSeed;
    private int trainingRuns;
    private long selectedBy;
    @Column(nullable = false, length = 500)
    private String selectionReason;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    public MemberClusterConfig(MemberClusterEvaluationResult result, long admin, String reason) {
        evaluationId = result.getEvaluation().getId();
        selectedK = result.getClusterCount();
        initialSeed = result.getBestSeed();
        trainingRuns = result.getEvaluation().getTrainingRuns();
        selectedBy = admin;
        selectionReason = reason;
        createdAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }
}
