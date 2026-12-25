package com.sh.aicommerce.batch.memberClustering.tasklet;

import com.sh.aicommerce.batch.memberClustering.model.MemberBehaviorWindow;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.cluster.repository.MemberClusterModelAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

@Slf4j
@RequiredArgsConstructor
public class ResolveAssignmentTasklet implements Tasklet {
    public static final String ASSIGNMENT_BATCH_ID = "assignmentBatchId";
    public static final String MODEL_ID = "modelId";
    public static final String FROM_AT = "fromAt";
    public static final String TO_AT = "toAt";

    private final MemberClusterModelAssignmentRepository assignments;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        var source = assignments.findLatestCompletedAssignment()
                .orElseThrow(() -> new MemberClusterException("추천에 사용할 완료된 회원 배정 결과가 없습니다."));

        if (source.getModelCount() != 1 || source.getInvalidCount() != 0 || source.getMemberCount() < 1) {
            throw new MemberClusterException("배정 모델 또는 군집 정보가 유효하지 않습니다. batchId="
                    + source.getAssignmentBatchId());
        }

        var window = MemberBehaviorWindow.fromStartedAt(source.getStartedAt());
        var context = contribution.getStepExecution().getExecutionContext();

        // Context에 저장해서 다음 Step에서 활용할 수 있도록 설정
        context.putLong(ASSIGNMENT_BATCH_ID, source.getAssignmentBatchId());
        context.putLong(MODEL_ID, source.getModelId());
        context.putString(FROM_AT, window.from().toString());
        context.putString(TO_AT, window.to().toString());
        log.info("[추천 배정 기준 확정] executionId={} assignmentBatchId={} modelId={} members={} from={} to={}",
                contribution.getStepExecution().getJobExecutionId(), source.getAssignmentBatchId(),
                source.getModelId(), source.getMemberCount(), window.from(), window.to());
        return RepeatStatus.FINISHED;
    }
}
