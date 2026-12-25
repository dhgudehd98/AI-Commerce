package com.sh.aicommerce.batch.memberClustering.config;

import com.sh.aicommerce.batch.memberClustering.dto.MemberBehaviorVector;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.model.MemberBehaviorWindow;
import com.sh.aicommerce.entity.MemberClusterCenters;
import com.sh.aicommerce.batch.memberClustering.dto.MemberClusterUpdate;
import com.sh.aicommerce.batch.memberClustering.listener.MemberClusteringListener;
import com.sh.aicommerce.batch.memberClustering.listener.TrainingSelectionListener;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.repeat.RepeatStatus;
import com.sh.aicommerce.batch.memberClustering.service.ClusterModelVersions;
import org.springframework.batch.core.StepExecution;
import org.springframework.beans.factory.annotation.Qualifier;
import com.sh.aicommerce.batch.memberClustering.processor.AssignMemberToClusterProcessor;
import com.sh.aicommerce.batch.memberClustering.reader.AssignMemberToClusterReader;
import com.sh.aicommerce.batch.memberClustering.tasklet.TrainMemberClusterTasklet;
import org.springframework.batch.core.step.tasklet.Tasklet;
import com.sh.aicommerce.batch.memberClustering.service.MemberProductVectorBuilder;
import com.sh.aicommerce.batch.memberClustering.wrtier.AssignMemberToClusterWriter;
import com.sh.aicommerce.cluster.repository.MemberClusterAssignmentRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterCentersRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterProfileRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterModelAssignmentRepository;
import com.sh.aicommerce.product.embedding.ProductEmbeddingRepository;
import org.springframework.ai.autoconfigure.openai.OpenAiEmbeddingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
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
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.ApplicationRunner;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class MemberClusteringConfig {

    private final PlatformTransactionManager transactionManager;
    private final JobRepository jobRepository;

    private final ProductEmbeddingRepository productEmbeddingRepository;
    private final OpenAiEmbeddingProperties embeddingProperties;
    private final MemberClusterAssignmentRepository clusterAssignmentRepository;
    private final MemberClusterCentersRepository centersRepository;
    private final MemberClusterProfileRepository profileRepository;
    private final MemberClusterModelAssignmentRepository modelAssignmentRepository;

    @Value("${recommendation.batch.chunk-size:100}")
    private int chunkSize;

    @Value("${recommendation.cluster.purchase-weight:5}")
    private double purchaseWeight; // 구매 해동 가중치

    @Value("${recommendation.cluster.wish-weight:3}")
    private double wishWeight; // 위시 리스트 가중치

    @Value("${recommendation.cluster.half-life-days:3}")
    private double halfLifeDays;

    @Bean
    public Job trainMemberClusterJob(@Qualifier("trainMemberClusterModelStep") Step step,
                                     MemberClusteringListener listener, TrainingSelectionListener selection) {
        return new JobBuilder("trainMemberClusterJob", jobRepository)
                .listener(listener).listener(selection).start(step).build();
    }

    @Bean
    public Job assignMemberClusterJob(@Qualifier("assignMembersToClustersStep") Step step,
                                      MemberClusteringListener listener) {
        return new JobBuilder("assignMemberClusterJob", jobRepository).listener(listener).start(step).build();
    }

    @Bean
    public Step trainMemberClusterModelStep(
            @Qualifier("trainMemberClusterTasklet") Tasklet trainMemberClusterTasklet) {
        return new StepBuilder("trainMemberClusterModelStep", jobRepository)
                .tasklet(trainMemberClusterTasklet, transactionManager)
                .build();
    }

    @Bean
    @StepScope
    public Tasklet trainMemberClusterTasklet(
            @Value("#{jobParameters['startedAt']}") String startedAt,
            @Value("#{jobExecutionContext['selectedK']}") Integer trainingK
    ) {
        if (trainingK == null) {
            return (contribution, context) -> {
                contribution.setExitStatus(new ExitStatus("NO_SELECTION"));
                return RepeatStatus.FINISHED;
            };
        }
        var window = MemberBehaviorWindow.fromStartedAt(startedAt);
        String model = embeddingProperties.getOptions().getModel();
        return new TrainMemberClusterTasklet(centersRepository, memberBehaviorReader(window, true, model),
                model, window.to(), trainingK);
    }

    @Bean
    public Step assignMembersToClustersStep(
            ItemStreamReader<MemberBehaviorVector> assignMemberToClusterReader,
            ItemProcessor<MemberBehaviorVector, MemberClusterUpdate> assignMemberToClusterProcessor,
            ItemWriter<MemberClusterUpdate> assignMemberToClusterWriter
    ) {
        return new StepBuilder("assignMembersToClustersStep", jobRepository)
                .<MemberBehaviorVector, MemberClusterUpdate>chunk(chunkSize, transactionManager)
                .reader(assignMemberToClusterReader)
                .processor(assignMemberToClusterProcessor)
                .writer(assignMemberToClusterWriter)
                .build();
    }

    @Bean
    @StepScope
    public AssignMemberToClusterReader assignMemberToClusterReader(
            @Value("#{jobParameters['startedAt']}") String startedAt,
            @Value("#{jobParameters['targetMemberId']}") Long targetMemberId,
            @Value("#{jobParameters['targetModelId']}") Long targetModelId
    ) {
        if (targetMemberId == null && targetModelId == null) {
            return memberBehaviorReader(MemberBehaviorWindow.fromStartedAt(startedAt), false,
                    embeddingProperties.getOptions().getModel());
        }
        if (targetMemberId == null || targetModelId == null || targetMemberId <= 0 || targetModelId <= 0) {
            throw new MemberClusterException("단건 배정에는 유효한 회원 ID와 모델 ID가 필요합니다.");
        }
        var model = targetModel(targetModelId);
        var reader = memberBehaviorReader(MemberBehaviorWindow.fromStartedAt(startedAt), false, model.getEmbeddingModel());
        reader.restrictToMember(targetMemberId);
        return reader;
    }

    private MemberClusterCenters targetModel(Long modelId) {
        return centersRepository.findById(modelId)
                .orElseThrow(() -> new MemberClusterException("지정한 배정 모델이 없습니다."));
    }

    private AssignMemberToClusterReader memberBehaviorReader(MemberBehaviorWindow window, boolean initialTraining,
                                                             String modelName) {
        var vectorBuilder = new MemberProductVectorBuilder(productEmbeddingRepository,
                modelName, purchaseWeight, wishWeight, halfLifeDays);
        return new AssignMemberToClusterReader(window.from(), window.to(), chunkSize, clusterAssignmentRepository,
                vectorBuilder, profileRepository, initialTraining);
    }

    @Bean
    @StepScope
    public ItemProcessor<MemberBehaviorVector, MemberClusterUpdate> assignMemberToClusterProcessor(
            @Value("#{stepExecution}") StepExecution step,
            @Value("#{jobParameters['startedAt']}") String startedAt
    ) {
        var cutoff = LocalDateTime.parse(startedAt);
        var versions = new ClusterModelVersions(centersRepository, embeddingProperties.getOptions().getModel());
        Long targetModelId = step.getJobParameters().getLong("targetModelId");
        var models = targetModelId == null ? versions.pin(cutoff, step.getExecutionContext())
                : List.of(targetModel(targetModelId));
        log.info("[회원 군집 배정 모델 고정] 배정K={} modelKey={}",
                models.get(0).getRequestedK(), models.get(0).getModelKey());
        return new AssignMemberToClusterProcessor(step.getJobExecution().getJobInstance().getId(), cutoff, models);
    }

    @Bean
    @StepScope
    public ItemWriter<MemberClusterUpdate> assignMemberToClusterWriter() {

        return new AssignMemberToClusterWriter(modelAssignmentRepository, profileRepository);

    }

}
