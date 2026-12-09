package com.sh.aicommerce.batch.recommendation.listener;


import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Component
public class RecommendationStepListener implements StepExecutionListener, ChunkListener {

    @Override
    public void beforeStep(StepExecution execution) {
        log.info("[추천 배치 Step 시작] stepName={} batchId={} stepExecutionId={}",
                execution.getStepName(), execution.getJobExecution().getJobInstance().getId(), execution.getId());
    }

    @Override
    public void afterChunk(ChunkContext context) {
        StepExecution execution = context.getStepContext().getStepExecution();
        log.debug("[추천 배치 chunk 커밋] stepName={} stepExecutionId={} commits={} totalRead={} totalWritten={}",
                execution.getStepName(), execution.getId(), execution.getCommitCount(),
                execution.getReadCount(), execution.getWriteCount());
    }

    @Override
    public ExitStatus afterStep(StepExecution execution) {
        long elapsedMs = Duration.between(execution.getStartTime(), LocalDateTime.now()).toMillis();
        log.info("[추천 배치 Step 종료] stepName={} batchId={} stepExecutionId={} status={} read={} filtered={} written={} commits={} rollbacks={} elapsedMs={}",
                execution.getStepName(), execution.getJobExecution().getJobInstance().getId(), execution.getId(),
                execution.getStatus(), execution.getReadCount(), execution.getFilterCount(),
                execution.getWriteCount(), execution.getCommitCount(), execution.getRollbackCount(), elapsedMs);

        execution.getFailureExceptions().forEach(exception ->
                log.error("[추천 배치 Step 실패] stepName={} stepExecutionId={}",
                        execution.getStepName(), execution.getId(), exception));
        return null;
    }
}
