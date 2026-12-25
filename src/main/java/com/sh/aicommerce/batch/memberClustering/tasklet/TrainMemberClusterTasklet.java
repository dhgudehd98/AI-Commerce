package com.sh.aicommerce.batch.memberClustering.tasklet;

import com.sh.aicommerce.batch.memberClustering.dto.MemberBehaviorVector;
import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterModel;
import com.sh.aicommerce.batch.memberClustering.service.ClusterModelVersions;
import com.sh.aicommerce.cluster.repository.MemberClusterCentersRepository;
import com.sh.aicommerce.entity.MemberClusterCenters;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.repeat.RepeatStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class TrainMemberClusterTasklet implements Tasklet {

    private final MemberClusterCentersRepository centersRepository;
    private final ItemStreamReader<MemberBehaviorVector> reader;
    private final String embeddingModel;
    private final LocalDateTime cutoff;
    private final int selectedK;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        var versions = new ClusterModelVersions(centersRepository, embeddingModel);
        String version = ClusterModelVersions.version(cutoff);
        String active = versions.latestKey(cutoff, selectedK);
        if (MemberClusterCenters.key(selectedK, version).equals(active)) {
            versions.load(active);
            return RepeatStatus.FINISHED;
        }
        MemberClusterCenters previous = active == null ? null : versions.load(active);
        List<double[]> samples = new ArrayList<>();
        int skipped = 0;
        reader.open(new ExecutionContext());
        try {
            MemberBehaviorVector member;
            while ((member = reader.read()) != null) {
                if (member.embedding() == null) {
                    skipped++;
                } else {
                    samples.add(member.embedding());
                }
            }
        } finally {
            reader.close();
        }

        var best = new ClusterEvaluation().trainSelected(samples, selectedK);
        double score = evaluate(samples, best.centers(), selectedK);
        Double baseline = previous == null ? null : evaluate(samples, previous.toVectors(), selectedK);
        log.info("[군집 평가] version={} k={} seed={} loss={} samples={} skipped={} cosine={} previous={}",
                version, selectedK, best.seed(), best.loss(), samples.size(), skipped, score, baseline);
        if (baseline != null && score < baseline) {
            log.warn("[군집 공개 보류] 기존 모델의 평균 코사인 유사도가 더 높습니다. modelKey={}", active);
            return RepeatStatus.FINISHED;
        }
        var model = MemberClusterCenters.create(selectedK, embeddingModel, best.centers(), version);
        model.recordSelection((Long) contribution.getStepExecution().getJobExecution().getExecutionContext().get("clusterConfigId"));
        centersRepository.saveAll(List.of(model));
        return RepeatStatus.FINISHED;
    }

    private double evaluate(List<double[]> samples, double[][] centers, int requestedK) {
        if (centers.length != requestedK) {
            throw new MemberClusterException("실제 군집 수가 요청한 K와 다릅니다. K=" + requestedK);
        }
        for (double[] center : centers) {
            if (!MemberClusterModel.normalize(center)) {
                throw new MemberClusterException("유효하지 않은 군집 중심점입니다.");
            }
        }
        var model = new MemberClusterModel(centers);
        double sum = 0;
        for (double[] sample : samples) {
            double[] nearest = centers[model.predict(sample)];
            for (int i = 0; i < sample.length; i++) {
                sum += sample[i] * nearest[i];
            }
        }
        return sum / samples.size();
    }
}
