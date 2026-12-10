package com.sh.aicommerce.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.scope.context.ChunkContext;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
public abstract class BatchStepLoggingListener implements StepExecutionListener, ChunkListener {

    private final String batchName;

    protected BatchStepLoggingListener(String batchName) {
        this.batchName = batchName;
    }

    @Override
    public void beforeStep(StepExecution execution) {
        log.info("[{} Step 시작] stepName={} batchId={} stepExecutionId={}",
                batchName, execution.getStepName(), execution.getJobExecution().getJobInstance().getId(), execution.getId());
    }

    @Override
    public void afterChunk(ChunkContext context) {
        StepExecution execution = context.getStepContext().getStepExecution();
        log.debug("[{} chunk 커밋] stepName={} stepExecutionId={} commits={} totalRead={} totalWritten={}",
                batchName, execution.getStepName(), execution.getId(), execution.getCommitCount(),
                execution.getReadCount(), execution.getWriteCount());
    }

    @Override
    public ExitStatus afterStep(StepExecution execution) {
        long elapsedMs = Duration.between(execution.getStartTime(), LocalDateTime.now()).toMillis();
        log.info("[{} Step 종료] stepName={} batchId={} stepExecutionId={} status={} read={} filtered={} written={} commits={} rollbacks={} elapsedMs={}",
                batchName, execution.getStepName(), execution.getJobExecution().getJobInstance().getId(), execution.getId(),
                execution.getStatus(), execution.getReadCount(), execution.getFilterCount(),
                execution.getWriteCount(), execution.getCommitCount(), execution.getRollbackCount(), elapsedMs);

        execution.getFailureExceptions().forEach(exception ->
                log.error("[{} Step 실패] stepName={} stepExecutionId={}",
                        batchName, execution.getStepName(), execution.getId(), exception));
        return null;
    }
}
