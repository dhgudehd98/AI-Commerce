package com.sh.aicommerce.batch.recommendation.config;

import com.sh.aicommerce.batch.recommendation.dto.GenerateProductCandidate;
import com.sh.aicommerce.batch.recommendation.dto.MemberInterestInput;
import com.sh.aicommerce.batch.recommendation.listener.ProductRecommendationJobListener;
import com.sh.aicommerce.batch.recommendation.listener.RecommendationStepListener;
import com.sh.aicommerce.batch.recommendation.processor.CandidateProcessor;
import com.sh.aicommerce.batch.recommendation.processor.MemberInterestProcessor;
import com.sh.aicommerce.batch.recommendation.reader.CandidateReader;
import com.sh.aicommerce.batch.recommendation.reader.MemberInterestReader;
import com.sh.aicommerce.batch.recommendation.tasklet.PublishRecommendationVersionTasklet;
import com.sh.aicommerce.batch.recommendation.writer.CandidateWriter;
import com.sh.aicommerce.batch.recommendation.writer.MemberInterestWriter;
import com.sh.aicommerce.entity.MemberInterest;
import com.sh.aicommerce.entity.RecommendationCandidate;
import com.sh.aicommerce.memberInterest.repository.MemberInterestRepository;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class ProductRecommendationJobConfig {

    private final PlatformTransactionManager transactionManager;
    private final JobRepository jobRepository;

    private final RecommendationCandidateRepository candidateRepository;
    private final MemberInterestRepository interestRepository;

    @Value("${recommendation.batch.chunk-size:100}")
    private int chunkSize;

    @Bean
    public Job productRecommendationJob(
            Step calculateMemberInterestStep,
            Step generateProductCandidatesStep,
            Step publishRecommendationVersionStep,
            ProductRecommendationJobListener listener

    ) {
        return new JobBuilder("productRecommendationJob", jobRepository)
                .validator(parameters -> {
                    try {
                        LocalDateTime.parse(parameters.getString("startedAt"));
                    } catch (RuntimeException e) {
                        throw new JobParametersInvalidException("JobParameter 양식이 잘못되었습니다. 다시 확인해주세요.");
                    }
                })
                .listener(listener)
                .start(calculateMemberInterestStep)
                .next(generateProductCandidatesStep)
                .next(publishRecommendationVersionStep)
                .build();
    }

    @Bean
    public Step calculateMemberInterestStep(
            ItemStreamReader<MemberInterestInput> interestReader,
            ItemProcessor<MemberInterestInput, MemberInterest> interestProcessor,
            ItemWriter<MemberInterest> interestWriter,
            RecommendationStepListener listener
    ) {
        return new StepBuilder("calculateMemberInterestStep", jobRepository)
                .<MemberInterestInput, MemberInterest>chunk(chunkSize, transactionManager)
                .reader(interestReader)
                .processor(interestProcessor)
                .writer(interestWriter)
                .listener((StepExecutionListener) listener)
                .listener((ChunkListener) listener)
                .build();
    }

    @Bean
    @StepScope
    public ItemStreamReader<MemberInterestInput> interestReader(
            @Value("#{jobParameters['startedAt']}") String startedAt
    ) {
        LocalDateTime toAt = LocalDateTime.parse(startedAt);
        LocalDateTime fromAt = toAt.minusDays(7);
        return new MemberInterestReader(interestRepository, fromAt, toAt, chunkSize);
    }

    @Bean
    @StepScope
    public ItemProcessor<MemberInterestInput, MemberInterest> interestProcessor(
            @Value("#{stepExecution.jobExecution.jobInstance.id}") Long batchId
    ) {
        return new MemberInterestProcessor(batchId);
    }

    @Bean
    @StepScope
    public ItemWriter<MemberInterest> interestWriter() {
        return new MemberInterestWriter(interestRepository);
    }

    @Bean
    public Step generateProductCandidatesStep(
            ItemStreamReader<GenerateProductCandidate> candidateReader,
            ItemProcessor<GenerateProductCandidate, RecommendationCandidate> candidateProcessor,
            ItemWriter<RecommendationCandidate> candidateWriter,
            RecommendationStepListener listener
    ) {

        return new StepBuilder("candidateStep", jobRepository)
                .<GenerateProductCandidate, RecommendationCandidate>chunk(chunkSize,transactionManager)
                .reader(candidateReader)
                .processor(candidateProcessor)
                .writer(candidateWriter)
                .listener((StepExecutionListener) listener)
                .listener((ChunkListener) listener)
                .build();

    }

    @Bean
    @StepScope
    public ItemStreamReader<GenerateProductCandidate> candidateReader(
            @Value("#{jobParameters['startedAt']}") String startedAt
    ) {
        LocalDateTime toAt = LocalDateTime.parse(startedAt);
        LocalDateTime fromAt = toAt.minusDays(7);
        return new CandidateReader(candidateRepository, fromAt, toAt, chunkSize);
    }

    @Bean
    @StepScope
    public ItemProcessor<GenerateProductCandidate, RecommendationCandidate> candidateProcessor(
            @Value("#{stepExecution.jobExecution.jobInstance.id}") Long batchId
    ) {
        return new CandidateProcessor(batchId);
    }

    @Bean
    @StepScope
    public ItemWriter<RecommendationCandidate> candidateWriter() {
        return new CandidateWriter(candidateRepository);
    }

    @Bean
    public Step publishRecommendationVersionStep(PublishRecommendationVersionTasklet tasklet) {
        return new StepBuilder("publishRecommendationVersionStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}
