package com.sh.aicommerce.batch.memberClustering.dto;

import com.sh.aicommerce.entity.MemberClusterModelAssignment;
import com.sh.aicommerce.entity.MemberClusterProfile;

import java.time.LocalDateTime;
import java.util.List;

public record MemberClusterUpdate(MemberClusterProfile profile, int primaryClusterId,
                                  List<MemberClusterModelAssignment> assignments, LocalDateTime windowEnd, double[] vector) {
}
