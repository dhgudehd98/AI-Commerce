package com.sh.aicommerce.batch.scheduler.memberCluster;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionException;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@Profile("!cluster-replay")
public class MemberClusterBatchScheduler {

    private static final String BATCH_TIME_ZONE = "Asia/Seoul";
    private static final ZoneId BATCH_ZONE = ZoneId.of(BATCH_TIME_ZONE);

    private final Job evaluation;
    private final JobLauncher jobLauncher;
    private final Job training;
    private final Job assignment;
    private final Job clusterRecommendation;

//    clusterRecommendationJob
    public MemberClusterBatchScheduler(JobLauncher jobLauncher,
            @Qualifier("memberClusterEvaluationJob") Job evaluation,
            @Qualifier("trainMemberClusterJob") Job training,
            @Qualifier("assignMemberClusterJob") Job assignment,
            @Qualifier("clusterRecommendationJob") Job clusterRecommendation) {
        this.jobLauncher = jobLauncher;
        this.evaluation = evaluation;
        this.training = training;
        this.assignment = assignment;
        this.clusterRecommendation = clusterRecommendation;
    }

    @Scheduled(cron = "0 19 17 * * *", zone = BATCH_TIME_ZONE)
    public void evaluate() {
        launch(evaluation);
    }

    @Scheduled(cron = "0 55 18 * * *", zone = BATCH_TIME_ZONE)
    public void train() {
        launch(training);
    }

    // 사용자 행동에 따른 사용자 배정(행동에 따라 군집이 이동 될 수 있음)
    @Scheduled(cron = "0 58 18 * * *", zone = BATCH_TIME_ZONE)
    public void assign() {
        launch(assignment);
    }


    @Scheduled(cron = "0 05 02 * * *", zone = BATCH_TIME_ZONE)
    public void clusterRecommendation() {
        launch(clusterRecommendation);
    }

    private void launch(Job job) {
        var startedAt = LocalDate.now(BATCH_ZONE).atStartOfDay();
        var parameters = new JobParametersBuilder()
                .addString("startedAt", startedAt.toString())
                .addLong("runtAt", System.currentTimeMillis()) // 임시 잡 파라미터 추가
                .toJobParameters();
        try {
            JobExecution execution = jobLauncher.run(job, parameters);
            log.info("[회원 군집 배치] job={} startedAt={} executionId={} status={}",
                    job.getName(), startedAt, execution.getId(), execution.getStatus());
        } catch (JobExecutionException e) {
            log.error("[회원 군집 배치 실행 실패] job={} startedAt={}", job.getName(), startedAt, e);
        }
    }
}
