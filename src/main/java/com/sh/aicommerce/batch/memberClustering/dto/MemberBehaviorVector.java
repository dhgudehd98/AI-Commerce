package com.sh.aicommerce.batch.memberClustering.dto;

import com.sh.aicommerce.entity.MemberClusterProfile;

public record MemberBehaviorVector(Long memberId, double[] embedding, MemberClusterProfile profile) {
}
