package com.sh.aicommerce.batch.memberClustering.tasklet;

import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.cluster.repository.ClusterRecommendationCandidateRepository;
import com.sh.aicommerce.entity.ClusterRecommendationCandidate;
import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationPublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

@RequiredArgsConstructor
public class PublishClusterRecommendationTasklet implements Tasklet {
    private final ClusterRecommendationCandidateRepository candidates;
    private final RecommendationPublicationRepository publications;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        var job = contribution.getStepExecution().getJobExecution();
        long batchId = job.getJobInstance().getId();
        var context = job.getExecutionContext();
        long assignmentId = context.getLong(ResolveAssignmentTasklet.ASSIGNMENT_BATCH_ID);
        long modelId = context.getLong(ResolveAssignmentTasklet.MODEL_ID);
        int expected = context.getInt(GenerateClusterCandidateTasklet.CANDIDATE_COUNT);
        var rows = candidates.findByBatchIdOrderByClusterIdAscRankingAsc(batchId);
        if (rows.isEmpty() || rows.size() != expected) {
            throw new MemberClusterException("추천 후보 저장 건수 불일치 batchId=" + batchId
                    + " expected=" + expected + " actual=" + rows.size());
        }

        ClusterRecommendationCandidate previous = null;
        for (var row : rows) {
            if (row.getAssignmentBatchId() != assignmentId || row.getModelId() != modelId
                    || row.getClusterId() < 0 || row.getBuyerCount() < 1
                    || row.getBuyerCount() > row.getMemberCount()) {
                throw new MemberClusterException("추천 후보 배정 정보 또는 구매자 수 오류 batchId=" + batchId);
            }
            if (previous != null && previous.getClusterId() != row.getClusterId()) {
                previous = null;
            }
            if (!validRank(previous, row)) {
                throw new MemberClusterException("군집 추천 순위 오류 batchId=" + batchId
                        + " clusterId=" + row.getClusterId() + " ranking=" + row.getRanking());
            }
            previous = row;
        }
        publications.publish(RecommendationPublication.CLUSTER_RECOMMENDATION_ID, batchId);
        return RepeatStatus.FINISHED;
    }

    private boolean validRank(ClusterRecommendationCandidate previous, ClusterRecommendationCandidate row) {
        if (previous == null) {
            return row.getRanking() == 1;
        }
        return row.getRanking() == previous.getRanking() + 1
                && row.getRanking() <= GenerateClusterCandidateTasklet.MAX_PRODUCTS_PER_CLUSTER
                && row.getMemberCount() == previous.getMemberCount()
                && (row.getBuyerCount() < previous.getBuyerCount()
                    || (row.getBuyerCount() == previous.getBuyerCount() && row.getProductId() > previous.getProductId()));
    }
}
