package com.sh.aicommerce.batch.memberClustering.tasklet;

import com.sh.aicommerce.batch.memberClustering.dto.ClusterCandidateProduct;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.cluster.repository.ClusterRecommendationCandidateRepository;
import com.sh.aicommerce.entity.ClusterRecommendationCandidate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class GenerateClusterCandidateTasklet implements Tasklet {

    private final Long assignBatchId;
    private final Long modelId;
    private final LocalDateTime fromAt;
    private final LocalDateTime toAt;
    static final int MAX_PRODUCTS_PER_CLUSTER = 100;
    public static final String CANDIDATE_COUNT = "candidateCount";

    private final ClusterRecommendationCandidateRepository candidateRepository;


    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        Long batchId = contribution.getStepExecution()
                .getJobExecution()
                .getJobInstance()
                .getId();

        log.info("[군집 추천 후보 조회] batchId={} assignmentBatchId={} modelId={} from={} to={} limit={}",
                batchId, assignBatchId, modelId, fromAt, toAt, MAX_PRODUCTS_PER_CLUSTER);

        List<ClusterCandidateProduct> clusterCandidateProducts = candidateRepository
                .findClusterProducts(assignBatchId, modelId, fromAt, toAt, MAX_PRODUCTS_PER_CLUSTER);

        if (clusterCandidateProducts.isEmpty()) {
            log.warn("[군집 추천 후보 없음] batchId={} assignmentBatchId={} modelId={}",
                    batchId, assignBatchId, modelId);
            throw new MemberClusterException("추천 후보 상품이 존재하지 않습니다.");
        }

        List<ClusterRecommendationCandidate> candidates = new ArrayList<>();

        for (ClusterCandidateProduct cluster : clusterCandidateProducts) {

            ClusterRecommendationCandidate recommendationCandidate = ClusterRecommendationCandidate.create(
                    batchId,
                    assignBatchId,
                    modelId,
                    cluster.getClusterId(),
                    cluster.getProductId(),
                    cluster.getBuyerCount(),
                    cluster.getMemberCount(),
                    cluster.getRanking());

            candidates.add(recommendationCandidate);
        }

        if (log.isInfoEnabled()) {
            var counts = candidates.stream().collect(Collectors.groupingBy(
                    ClusterRecommendationCandidate::getClusterId, TreeMap::new, Collectors.counting()));
            log.info("[군집 추천 후보 집계] batchId={} modelId={} total={} countsByCluster={}",
                    batchId, modelId, candidates.size(), counts);
        }

        candidateRepository.saveAll(candidates);
        contribution.getStepExecution().getExecutionContext().putInt(CANDIDATE_COUNT, candidates.size());

        return RepeatStatus.FINISHED;
    }


}