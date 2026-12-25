package com.sh.aicommerce.batch.memberClustering.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;

import java.time.Duration;

@Slf4j
public class ClusterRecommendationLogListener implements JobExecutionListener {
    @Override
    public void beforeJob(JobExecution execution) {
        log.info("[군집 추천 배치 시작] batchId={} executionId={}",
                execution.getJobInstance().getId(), execution.getId());
    }

    @Override
    public void afterJob(JobExecution execution) {
        Long elapsedMs = execution.getStartTime() == null || execution.getEndTime() == null
                ? null : Duration.between(execution.getStartTime(), execution.getEndTime()).toMillis();
        Long batchId = execution.getJobInstance().getId();
        if (execution.getStatus() == BatchStatus.FAILED) {
            String step = execution.getStepExecutions().stream()
                    .filter(s -> s.getStatus() == BatchStatus.FAILED)
                    .map(StepExecution::getStepName).findFirst().orElse("job");
            String cause = execution.getAllFailureExceptions().stream()
                    .map(error -> error.getClass().getSimpleName()).findFirst().orElse("unknown");
            log.error("[군집 추천 배치 실패] batchId={} executionId={} step={} cause={} elapsedMs={}",
                    batchId, execution.getId(), step, cause, elapsedMs);
            return;
        }
        log.info("[군집 추천 배치 종료] batchId={} executionId={} status={} elapsedMs={}",
                batchId, execution.getId(), execution.getStatus(), elapsedMs);
    }
}
