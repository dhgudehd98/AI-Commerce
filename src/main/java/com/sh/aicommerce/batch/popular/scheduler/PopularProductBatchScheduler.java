package com.sh.aicommerce.batch.popular.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Component
public class PopularProductBatchScheduler {

    private static final String BATCH_TIME_ZONE = "Asia/Seoul";
    private static final ZoneId BATCH_ZONE = ZoneId.of(BATCH_TIME_ZONE);

    private final JobLauncher jobLauncher;
    private final Job popularProductJob;

    public PopularProductBatchScheduler(
            JobLauncher jobLauncher, @Qualifier("popularProductJob") Job popularProductJob
    ) {
        this.jobLauncher = jobLauncher;
        this.popularProductJob = popularProductJob;
    }

    @Scheduled(cron = "${popular.batch.cron:0 17 2 * * *}", zone = BATCH_TIME_ZONE)
    public void runPopularProductJob() {
        LocalDateTime startedAt = LocalDateTime.now(BATCH_ZONE);
        JobParameters parameters = new JobParametersBuilder()
                .addString("startedAt", startedAt.toString())
                .toJobParameters();

        log.info("[인기 상품 배치 실행 요청] startedAt={}", startedAt);
        try {
            JobExecution execution = jobLauncher.run(popularProductJob, parameters);
            log.info("[인기 상품 배치 실행 상태] startedAt={} batchId={} executionId={} status={}",
                    startedAt, execution.getJobInstance().getId(), execution.getId(), execution.getStatus());
        } catch (JobExecutionException e) {
            log.error("[인기 상품 배치 시작 실패] startedAt={}", startedAt, e);
        }
    }
}
