package com.sh.aicommerce.admin.cluster.dto;

import com.sh.aicommerce.entity.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ClusterAdminDto {
    private ClusterAdminDto() {}

    public record Selection(int k, String reason) {}

    public record Run(long id, long executionId, String status, LocalDateTime fromAt, LocalDateTime toAt,
                      Integer members, Long sourceMembers, Integer purchases, String model, Integer runs,
                      Integer elbowK, Integer bestSilhouetteK, Integer bestAriK, String failureType) {
        public static Run of(MemberClusterEvaluation e) {
            return new Run(e.getId(), e.getJobExecutionId(), e.getStatus().name(), e.getFromAt(), e.getToAt(),
                    e.getMemberCount(), e.getSourceMembers(), e.getPurchaseCount(), e.getEmbeddingModel(),
                    e.getTrainingRuns(), e.getElbowK(), e.getBestSilhouetteK(), e.getBestAriK(), e.getFailureType());
        }
    }

    public record Score(int k, int successfulRuns, long seed, double loss, Double reduction,
                        Double silhouette, Double ari, int minMembers, int maxMembers) {
        public static Score of(MemberClusterEvaluationResult r) {
            return new Score(r.getClusterCount(), r.getSuccessfulRuns(), r.getBestSeed(), r.getCosineLoss(),
                    r.getReductionPercent(), r.getSilhouetteScore(), r.getMeanAri(), r.getMinMembers(), r.getMaxMembers());
        }
    }

    public record Cluster(int id, int members, double similarity, double loss, Map<String,Integer> categories) {
        public static Cluster of(MemberClusterEvaluationCluster c) {
            return new Cluster(c.getClusterId(), c.getMemberCount(), c.getAverageSimilarity(),
                    c.getAverageLoss(), c.getCategoryDistribution());
        }
    }

    public record Detail(Run run, List<Score> scores, Map<Integer,List<Cluster>> clusters) {}

    public record Config(long id, long evaluationId, int k, long seed, int runs, long adminId,
                         String reason, LocalDateTime createdAt) {
        public static Config of(MemberClusterConfig c) {
            return new Config(c.getId(), c.getEvaluationId(), c.getSelectedK(), c.getInitialSeed(),
                    c.getTrainingRuns(), c.getSelectedBy(), c.getSelectionReason(), c.getCreatedAt());
        }
    }
}
