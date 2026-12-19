package com.sh.aicommerce.batch.popular.config;

import com.sh.aicommerce.batch.popular.tasklet.GeneratePopularProductTasklet;
import com.sh.aicommerce.batch.popular.listener.PopularProductStepListener;
import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.popularProduct.repository.PopularProductRepository;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationPublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class PopularProductJobConfig {

    private static final int LOOKBACK_DAYS = 7;

    private final PlatformTransactionManager transactionManager;
    private final JobRepository jobRepository;
    private final PopularProductRepository popularProductRepository;

    @Bean
    public Job popularProductJob(
            @Qualifier("generatePopularProductStep") Step generatePopularProductStep,
            @Qualifier("publishPopularProductVersionStep") Step publishPopularProductVersionStep
    ) {
        return new JobBuilder("popularProductJob", jobRepository)
                .validator(parameters -> {
                    try {
                        LocalDateTime.parse(parameters.getString("startedAt"));
                    } catch (RuntimeException e) {
                        throw new JobParametersInvalidException("startedAt은 ISO 지역 날짜와 시간 형식이어야 합니다.");
                    }
                })
                .start(generatePopularProductStep)
                .next(publishPopularProductVersionStep)
                .build();
    }

    @Bean
    public Step generatePopularProductStep(GeneratePopularProductTasklet tasklet,
                                           PopularProductStepListener listener) {
        return new StepBuilder("generatePopularProductStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .listener((StepExecutionListener) listener)
                .build();
    }

    @Bean
    @StepScope
    public GeneratePopularProductTasklet generatePopularProductTasklet(
            @Value("#{jobParameters['startedAt']}") String startedAt
    ) {
        LocalDateTime to = LocalDateTime.parse(startedAt);
        return new GeneratePopularProductTasklet(to.minusDays(LOOKBACK_DAYS), to, popularProductRepository);
    }

    @Bean
    public Step publishPopularProductVersionStep(
            RecommendationPublicationRepository publicationRepository,
            PopularProductStepListener listener
    ) {
        return new StepBuilder("publishPopularProductVersionStep", jobRepository)
                .tasklet((contribution, context) -> {
                    long batchId = contribution.getStepExecution().getJobExecution().getJobInstance().getId();
                    publicationRepository.publish(RecommendationPublication.POPULAR_PRODUCT_ID, batchId);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .listener((StepExecutionListener) listener)
                .build();
    }
}
