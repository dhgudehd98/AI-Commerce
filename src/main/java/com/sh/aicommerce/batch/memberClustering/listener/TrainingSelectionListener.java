package com.sh.aicommerce.batch.memberClustering.listener;

import com.sh.aicommerce.batch.memberClustering.model.MemberBehaviorWindow;
import com.sh.aicommerce.cluster.repository.MemberClusterConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j
public class TrainingSelectionListener implements JobExecutionListener {
    private final MemberClusterConfigRepository configs;
    private final JobRepository jobs;

    @Override
    public void beforeJob(JobExecution execution) {
        var parameters = execution.getJobParameters();
        var context = execution.getExecutionContext();
        if (context.containsKey("clusterConfigId")) {
            return;
        }
        var window = MemberBehaviorWindow.fromStartedAt(parameters.getString("startedAt"));
        var selection = configs.latestForWindow(window.from(), window.to());
        if (selection.isEmpty()) {
            log.warn("[군집 학습 생략] 해당 기간에 선택된 K가 없습니다. startedAt={}", window.to());
            return;
        }
        var config = selection.get();
        context.putLong("clusterConfigId", config.getId());
        context.putLong("evaluationId", config.getEvaluationId());
        context.putInt("selectedK", config.getSelectedK());
        // 학습 트랜잭션이 실패해도 재시작 시 최초 선택을 복원한다.
        jobs.updateExecutionContext(execution);
        log.info("[군집 학습 설정] from={} to={} configId={} evaluationId={} selectedK={}",
                window.from(), window.to(), config.getId(), config.getEvaluationId(), config.getSelectedK());
    }
}
