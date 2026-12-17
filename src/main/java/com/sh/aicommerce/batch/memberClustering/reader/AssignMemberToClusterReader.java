package com.sh.aicommerce.batch.memberClustering.reader;

import com.sh.aicommerce.batch.memberClustering.dto.MemberBehaviorVector;
import com.sh.aicommerce.batch.memberClustering.service.MemberProductVectorBuilder;
import com.sh.aicommerce.cluster.repository.MemberClusterAssignmentRepository;
import com.sh.aicommerce.cluster.repository.MemberClusterProfileRepository;
import com.sh.aicommerce.entity.MemberClusterProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamReader;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class AssignMemberToClusterReader implements ItemStreamReader<MemberBehaviorVector> {

    private static final String CHECKPOINT_KEY = "memberClustering.lastMemberId";

    private final LocalDateTime fromAt;
    private final LocalDateTime toAt;
    private final int pageSize;
    private final MemberClusterAssignmentRepository clusterRepository;
    private final MemberProductVectorBuilder vectorBuilder;
    private final MemberClusterProfileRepository profileRepository;
    private final boolean initialTraining;

    private Iterator<MemberBehaviorVector> currentPage = Collections.emptyIterator();
    private long lastMemberId;
    private Long targetMemberId;

    public void restrictToMember(long memberId) {
        this.targetMemberId = memberId;
    }

    @Override
    public void open(ExecutionContext context) {
        lastMemberId = context.getLong(CHECKPOINT_KEY, 0L);
        currentPage = Collections.emptyIterator();
    }

    @Override
    public MemberBehaviorVector read() {
        if (!currentPage.hasNext()) {
            currentPage = nextPage().iterator();
        }
        if (!currentPage.hasNext()) {
            return null;
        }

        MemberBehaviorVector member = currentPage.next();
        lastMemberId = member.memberId();
        return member;
    }

    private List<MemberBehaviorVector> nextPage() {
        List<Long> memberIds;
        if (targetMemberId == null) {
            memberIds = clusterRepository.findMemberIdsForWindow(fromAt, toAt, lastMemberId, pageSize);
        } else {
            memberIds = lastMemberId < targetMemberId ? List.of(targetMemberId) : List.of();
        }
        if (memberIds.isEmpty()) {
            return List.of();
        }

        var signals = clusterRepository.findMemberProductSignals(fromAt, toAt, memberIds);
        Map<Long, double[]> vectors = vectorBuilder.build(signals, fromAt, toAt);
        Map<Long, MemberClusterProfile> profiles = new HashMap<>();
        if (!initialTraining) {
            profileRepository.findAllById(memberIds).forEach(profile -> profiles.put(profile.getMemberId(), profile));
        }
        return memberIds.stream()
                .map(memberId -> new MemberBehaviorVector(memberId, vectors.get(memberId), profiles.get(memberId)))
                .toList();
    }

    @Override
    public void update(ExecutionContext context) {
        context.putLong(CHECKPOINT_KEY, lastMemberId);
    }
}
