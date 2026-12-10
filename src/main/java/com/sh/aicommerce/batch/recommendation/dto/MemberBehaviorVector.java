package com.sh.aicommerce.batch.recommendation.dto;

import java.util.Map;

public record MemberBehaviorVector(
        Long memberId,
        Map<Long, Long> productScore // key : productId, value : score
) {
}
