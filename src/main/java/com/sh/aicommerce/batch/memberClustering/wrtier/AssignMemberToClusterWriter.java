package com.sh.aicommerce.batch.memberClustering.wrtier;

import com.sh.aicommerce.batch.memberClustering.dto.MemberClusterUpdate;
import com.sh.aicommerce.cluster.repository.MemberClusterModelAssignmentRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

@RequiredArgsConstructor
public class AssignMemberToClusterWriter implements ItemWriter<MemberClusterUpdate> {

    private final MemberClusterModelAssignmentRepository assignmentRepository;
    private final MemberClusterProfileRepository profileRepository;

    @Override
    public void write(Chunk<? extends MemberClusterUpdate> chunk) {
        for (MemberClusterUpdate update : chunk) {
            update.profile().update(update.primaryClusterId(), update.windowEnd(), update.vector());
        }
        profileRepository.saveAll(chunk.getItems().stream().map(MemberClusterUpdate::profile).toList());
        assignmentRepository.saveAll(chunk.getItems().stream().flatMap(update -> update.assignments().stream()).toList());
    }
}
