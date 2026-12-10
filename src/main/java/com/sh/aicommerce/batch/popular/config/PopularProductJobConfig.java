package com.sh.aicommerce.batch.popular.config;

import com.sh.aicommerce.batch.popular.dto.PopularProductCandidate;
import com.sh.aicommerce.batch.popular.processor.PopularProcessor;
import com.sh.aicommerce.batch.popular.reader.PopularReader;
import com.sh.aicommerce.batch.popular.writer.PopularWriter;
import com.sh.aicommerce.batch.recommendation.listener.RecommendationStepListener;
import com.sh.aicommerce.entity.RecommendationCandidate;
import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationPublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.item.ItemWriter;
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
    private final RecommendationCandidateRepository candidateRepository;

    @Value("${popular.batch.chunk-size:${recommendation.batch.chunk-size:100}}")
    private int chunkSize;

    @Bean
    public Job popularProductJob(
            @Qualifier("calculatePopularProductScoresStep") Step calculatePopularProductScoresStep,
            @Qualifier("publishPopularProductVersionStep") Step publishPopularProductVersionStep
    ) {
        return new JobBuilder("popularProductJob", jobRepository)
                .validator(parameters -> {
                    try {
                        LocalDateTime.parse(parameters.getString("startedAt"));
                    } catch (RuntimeException e) {
                        throw new JobParametersInvalidException("JobParameter 양식이 잘못되었습니다. 다시 확인해주세요.");
                    }
                })
                .start(calculatePopularProductScoresStep)
                .next(publishPopularProductVersionStep)
                .build();
    }

    @Bean
    public Step calculatePopularProductScoresStep(
            ItemStreamReader<PopularProductCandidate> candidateReader,
            ItemProcessor<PopularProductCandidate, RecommendationCandidate> candidateProcessor,
            ItemWriter<RecommendationCandidate> candidateWriter,
            RecommendationStepListener listener
    ) {
        return new StepBuilder("calculatePopularProductScoresStep", jobRepository)
                .<PopularProductCandidate, RecommendationCandidate>chunk(chunkSize, transactionManager)
                .reader(candidateReader)
                .processor(candidateProcessor)
                .writer(candidateWriter)
                .listener((StepExecutionListener) listener)
                .listener((ChunkListener) listener)
                .build();
    }

    @Bean
    @StepScope
    public ItemStreamReader<PopularProductCandidate> candidateReader(
            @Value("#{jobParameters['startedAt']}") String startedAt
    ) {
        LocalDateTime toAt = LocalDateTime.parse(startedAt);
        LocalDateTime fromAt = toAt.minusDays(LOOKBACK_DAYS);
        return new PopularReader(candidateRepository, fromAt, toAt, chunkSize);
    }

    @Bean
    @StepScope
    public ItemProcessor<PopularProductCandidate, RecommendationCandidate> candidateProcessor(
            @Value("#{stepExecution.jobExecution.jobInstance.id}") Long batchId
    ) {
        return new PopularProcessor(batchId);
    }

    @Bean
    @StepScope
    public ItemWriter<RecommendationCandidate> candidateWriter() {
        return new PopularWriter(candidateRepository);
    }

    @Bean
    public Step publishPopularProductVersionStep(
            RecommendationPublicationRepository publicationRepository,
            RecommendationStepListener listener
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
