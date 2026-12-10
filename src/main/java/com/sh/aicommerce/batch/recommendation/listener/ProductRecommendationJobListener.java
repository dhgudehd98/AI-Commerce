package com.sh.aicommerce.batch.recommendation.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ProductRecommendationJobListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution execution) {
        log.info("[추천 배치 시작] batchId={} jobExecutionId={} startedAt={}",
                execution.getJobInstance().getId(), execution.getId(),
                execution.getJobParameters().getString("startedAt"));
    }

    @Override
    public void afterJob(JobExecution execution) {
        log.info("[추천 배치 종료] batchId={} jobExecutionId={} status={} exitCode={}",
                execution.getJobInstance().getId(), execution.getId(),
                execution.getStatus(), execution.getExitStatus().getExitCode());
    }
}
