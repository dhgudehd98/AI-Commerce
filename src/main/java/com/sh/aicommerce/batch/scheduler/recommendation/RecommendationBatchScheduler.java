//package com.sh.aicommerce.batch.scheduler.recommendation;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.batch.core.*;
//import org.springframework.batch.core.launch.JobLauncher;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class RecommendationBatchScheduler {
//
//    private static final ZoneId BATCH_ZONE = ZoneId.of("Asia/Seoul");
//
//    private final JobLauncher jobLauncher;
//    private final Job productRecommendationJob;
//
//    @Scheduled(cron = "0 17 02 * * *", zone = "Asia/Seoul")
//    public void runPgTransactionCollection() {
//
//        LocalDateTime startedAt = LocalDateTime.now(BATCH_ZONE);
//
//        JobParameters parameters = new JobParametersBuilder()
//                .addString("startedAt", startedAt.toString())
////                .addLong("runtAt", System.currentTimeMillis()) // 임시 잡 파라미터 추가
//                .toJobParameters();
//
//        try {
//            JobExecution execution =
//                    jobLauncher.run(productRecommendationJob, parameters);
//
//            log.info("[사용자 상품 추천 배치 ] startedAt={} executionId={} status={}",
//                    startedAt, execution.getId(), execution.getStatus());
//        } catch (JobExecutionException e) {
//            log.error("[사용자 상품 추천 배치 실패 ] targetDate={}", startedAt, e);
//        }
//    }
//}