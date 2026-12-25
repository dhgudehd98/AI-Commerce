package com.sh.aicommerce.batch.memberClustering.processor;

import com.sh.aicommerce.batch.memberClustering.dto.MemberBehaviorVector;
import com.sh.aicommerce.batch.memberClustering.dto.MemberClusterUpdate;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterModel;
import com.sh.aicommerce.entity.MemberClusterCenters;
import com.sh.aicommerce.entity.MemberClusterModelAssignment;
import com.sh.aicommerce.entity.MemberClusterProfile;
import org.springframework.batch.item.ItemProcessor;

import java.time.LocalDateTime;
import java.util.List;

public class AssignMemberToClusterProcessor implements ItemProcessor<MemberBehaviorVector, MemberClusterUpdate> {

    private final Long batchId;
    private final LocalDateTime windowEnd;

    private final Long modelId;
    private final MemberClusterModel model;

    public AssignMemberToClusterProcessor(Long batchId, LocalDateTime windowEnd, List<MemberClusterCenters> centers) {
        if (centers.size() != 1) {
            throw new MemberClusterException("배정에는 공개 모델 한 개가 필요합니다.");
        }
        this.batchId = batchId;
        this.windowEnd = windowEnd;
        this.modelId = centers.get(0).getId();
        this.model = new MemberClusterModel(centers.get(0).toVectors());
    }

    @Override
    public MemberClusterUpdate process(MemberBehaviorVector member) {
        MemberClusterProfile profile = member.profile();
        double[] recent = member.embedding();
        if (profile != null && !profile.getLastProcessedAt().isBefore(windowEnd)) {
            return null;
        }
        if (recent == null) {
            // 과거 배정 이력은 유지하고 현재 프로필만 만료한다.
            if (profile == null || profile.getClusterId() == MemberClusterProfile.UNASSIGNED) {
                return null;
            }
            return new MemberClusterUpdate(profile, MemberClusterProfile.UNASSIGNED,
                    List.of(), windowEnd, new double[0]);
        }
        if (profile == null) {
            profile = MemberClusterProfile.create(member.memberId());
        }
        int clusterId = model.predict(recent);
        var assignment = new MemberClusterModelAssignment(modelId, batchId, member.memberId(), clusterId);
        return new MemberClusterUpdate(profile, clusterId, List.of(assignment), windowEnd, recent);
    }
}
