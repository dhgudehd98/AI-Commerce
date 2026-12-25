package com.sh.aicommerce.batch.memberClustering.service;

import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation.Report;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.cluster.repository.MemberClusterEvaluationClusterRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterEvaluationRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterEvaluationResultRepository;
import com.sh.aicommerce.entity.MemberClusterEvaluation;
import com.sh.aicommerce.entity.MemberClusterEvaluationCluster;
import com.sh.aicommerce.entity.MemberClusterEvaluationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberClusterEvaluationService {
    private final MemberClusterEvaluationRepository evaluations;
    private final MemberClusterEvaluationResultRepository results;
    private final MemberClusterEvaluationClusterRepository clusters;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void start(MemberClusterEvaluation evaluation) {
        evaluations.save(evaluation);
    }

    @Transactional
    public void complete(long executionId, Report report, long sourceMembers, int purchaseCount) {
        var evaluation = evaluations.findByJobExecutionId(executionId)
                .orElseThrow(() -> new MemberClusterException("평가 실행 이력이 없습니다."));
        evaluation.complete(report, sourceMembers, purchaseCount);
        for (var score : report.scores()) {
            var distribution = report.clustersByK().get(score.k());
            if (distribution == null || distribution.size() != score.k()
                    || distribution.stream().mapToInt(c -> c.members()).sum() != report.members()) {
                throw new MemberClusterException("군집 수 또는 회원 합계 불일치 K=" + score.k());
            }
            var result = results.save(new MemberClusterEvaluationResult(evaluation, score));
            clusters.saveAll(distribution.stream()
                    .map(cluster -> new MemberClusterEvaluationCluster(result, cluster)).toList());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(long executionId, String failureType) {
        evaluations.findByJobExecutionId(executionId).ifPresent(run -> run.fail(failureType));
    }
}
