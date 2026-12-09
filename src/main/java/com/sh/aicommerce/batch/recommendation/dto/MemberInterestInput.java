package com.sh.aicommerce.batch.recommendation.dto;

import java.util.List;

public record MemberInterestInput (
        Long memberId,
        List<PurchaseRecord> purchaseRecord,
        List<BehaviorRecord> behaviorRecords
){

}