package com.sh.aicommerce.batch.recommendation.tasklet;

import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationPublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PublishRecommendationVersionTasklet implements Tasklet {

    private final RecommendationPublicationRepository publicationRepository;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        long batchId = contribution.getStepExecution().getJobExecution().getJobInstance().getId();
        publicationRepository.publish(RecommendationPublication.SINGLETON_ID, batchId);
        return RepeatStatus.FINISHED;
    }
}
