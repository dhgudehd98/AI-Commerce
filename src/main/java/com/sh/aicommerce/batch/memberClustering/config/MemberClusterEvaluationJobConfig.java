package com.sh.aicommerce.batch.memberClustering.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sh.aicommerce.batch.memberClustering.evaluation.ClusterEvaluation;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.service.MemberProductVectorBuilder;
import com.sh.aicommerce.cluster.repository.MemberClusterAssignmentRepository;

import com.sh.aicommerce.product.embedding.ProductEmbeddingRepository;
import com.sh.aicommerce.batch.memberClustering.service.MemberClusterEvaluationService;
import com.sh.aicommerce.entity.MemberClusterEvaluation;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.openai.OpenAiEmbeddingProperties;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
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
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.TreeMap;

@Configuration
@Slf4j
public class MemberClusterEvaluationJobConfig {
    public static final String RESULT_KEY = "memberClusterEvaluation.report";

    @Bean
    public Job memberClusterEvaluationJob(JobRepository jobs,
            @Qualifier("memberClusterEvaluationStep") Step step) {
        return new JobBuilder("memberClusterEvaluationJob", jobs).start(step).build();
    }

    @Bean
    public Step memberClusterEvaluationStep(JobRepository jobs, PlatformTransactionManager transactions,
            MemberClusterAssignmentRepository purchases, ProductEmbeddingRepository embeddings,
            OpenAiEmbeddingProperties properties, ObjectMapper mapper, MemberClusterEvaluationService history,
            @Value("${recommendation.cluster.purchase-weight:5}") double purchaseWeight,
            @Value("${recommendation.cluster.wish-weight:3}") double wishWeight,
            @Value("${recommendation.batch.chunk-size:100}") int pageSize,
            @Value("${recommendation.cluster.half-life-days:3}") double halfLifeDays) {
        return new StepBuilder("memberClusterEvaluationStep", jobs).tasklet((contribution, context) -> {
            var step = contribution.getStepExecution();
            var to = cutoff(step.getJobParameters().getString("startedAt"));
            var from = to.minusWeeks(1);
            String model = properties.getOptions().getModel();
            history.start(new MemberClusterEvaluation(step.getJobExecutionId(), from, to, model, purchaseWeight, halfLifeDays));
            var builder = new MemberProductVectorBuilder(embeddings, model, purchaseWeight, wishWeight, halfLifeDays);
            var vectors = new TreeMap<Long, double[]>();
            Map<Long, Set<String>> categories = new TreeMap<>();
            int orderItems = 0;
            long afterId = 0;
            while (true) {
                var ids = purchases.findMemberIdsForWindow(from, to, afterId, pageSize);
                if (ids.isEmpty()) break;
                var signals = purchases.findMemberProductSignals(from, to, ids);
                vectors.putAll(builder.build(signals, from, to));
                for (var signal : signals) {
                    var counts = categories.computeIfAbsent(signal.getMemberId(), ignored -> new HashSet<>());
                    if (signal.getOrderItemId() != null) {
                        orderItems++;
                        counts.add(signal.getCategory() == null ? "UNKNOWN" : signal.getCategory());
                    }
                }
                afterId = ids.get(ids.size() - 1);
            }
            long members = categories.size();
            var report = new ClusterEvaluation().evaluate(vectors.values().stream().toList(),
                    vectors.keySet().stream().map(categories::get).toList());
            String json = mapper.writeValueAsString(Map.of(
                    "from", from.toString(), "to", to.toString(), "embeddingModel", model,
                    "orderItems", orderItems, "sourceMembers", members,
                    "excludedMembers", members - vectors.size(), "halfLifeDays", halfLifeDays, "wishWeight", wishWeight, "report", report));
            history.complete(step.getJobExecutionId(), report, members, orderItems);
            step.getExecutionContext().putString(RESULT_KEY, json);
            log.info("[회원 군집 평가] executionId={} members={} elbowK={}",
                    step.getJobExecutionId(), report.members(), report.elbowK());
            for (var score : report.scores()) {
                log.info("[군집 지표] executionId={} {}", step.getJobExecutionId(), score);
                for (var cluster : report.clustersByK().get(score.k())) {
                    log.info("[군집 분포] executionId={} K={} clusterId={} members={} categories={}",
                            step.getJobExecutionId(), score.k(), cluster.clusterId(), cluster.members(),
                            cluster.categoryMembers());
                }
            }
            return RepeatStatus.FINISHED;
        }, transactions).listener(new StepExecutionListener() {
            @Override
            public ExitStatus afterStep(StepExecution execution) {
                if (execution.getStatus() == BatchStatus.FAILED) {
                    String type = execution.getFailureExceptions().stream().findFirst()
                            .map(error -> error.getClass().getSimpleName()).orElse("UNKNOWN");
                    history.fail(execution.getJobExecutionId(), type);
                }
                return null;
            }
        }).build();
    }

    private LocalDateTime cutoff(String value) {
        if (value == null) {
            throw new MemberClusterException("평가 종료 시각 startedAt이 필요합니다.");
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new MemberClusterException("startedAt은 ISO 형식의 KST 기준 일시여야 합니다.");
        }
    }
}
