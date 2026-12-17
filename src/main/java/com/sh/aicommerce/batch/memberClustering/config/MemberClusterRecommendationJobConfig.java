package com.sh.aicommerce.batch.memberClustering.config;

import com.sh.aicommerce.batch.memberClustering.listener.ClusterRecommendationLogListener;
import com.sh.aicommerce.batch.memberClustering.tasklet.GenerateClusterCandidateTasklet;
import com.sh.aicommerce.batch.memberClustering.tasklet.ResolveAssignmentTasklet;
import com.sh.aicommerce.cluster.repository.ClusterRecommendationCandidateRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterModelAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.ExecutionContextPromotionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class MemberClusterRecommendationJobConfig {
    private final PlatformTransactionManager transactionManager;
    private final JobRepository jobRepository;

    private final ClusterRecommendationCandidateRepository recommendationCandidateRepository;

    @Bean
    public Job clusterRecommendationJob(
            @Qualifier("resolveAssignmentStep") Step resolveAssignmentStep,
            @Qualifier("generateClusterCandidateStep") Step generateClusterCandidateStep
    ) {
        return new JobBuilder("clusterRecommendationJob", jobRepository)
                .listener(new ClusterRecommendationLogListener())
                .start(resolveAssignmentStep)
                .next(generateClusterCandidateStep)
                .build();
    }

    @Bean
    public Step resolveAssignmentStep(MemberClusterModelAssignmentRepository assignments) {
        var promotion = new ExecutionContextPromotionListener();
        promotion.setKeys(new String[]{
                ResolveAssignmentTasklet.ASSIGNMENT_BATCH_ID, ResolveAssignmentTasklet.MODEL_ID,
                ResolveAssignmentTasklet.FROM_AT, ResolveAssignmentTasklet.TO_AT
        });
        promotion.setStrict(true);
        return new StepBuilder("resolveAssignmentStep", jobRepository)
                .tasklet(new ResolveAssignmentTasklet(assignments), transactionManager)
                .listener(promotion)
                .build();
    }

    @Bean
    public Step generateClusterCandidateStep(
            @Qualifier("generateClusterCandidateTasklet") GenerateClusterCandidateTasklet tasklet) {
        return new StepBuilder("generateClusterCandidateStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }

    @Bean
    @StepScope
    public GenerateClusterCandidateTasklet generateClusterCandidateTasklet(
            @Value("#{jobExecutionContext['assignmentBatchId']}") Long assignmentBatchId,
            @Value("#{jobExecutionContext['modelId']}") Long modelId,
            @Value("#{jobExecutionContext['fromAt']}") String fromAt,
            @Value("#{jobExecutionContext['toAt']}") String toAt
    ) {
        return new GenerateClusterCandidateTasklet(assignmentBatchId, modelId,
                LocalDateTime.parse(fromAt), LocalDateTime.parse(toAt), recommendationCandidateRepository);
    }
}
