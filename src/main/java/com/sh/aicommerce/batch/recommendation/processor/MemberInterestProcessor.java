package com.sh.aicommerce.batch.recommendation.processor;

import com.sh.aicommerce.batch.recommendation.dto.*;
import com.sh.aicommerce.entity.MemberInterest;
import com.sh.aicommerce.enums.behavior.EventType;
import org.springframework.batch.item.ItemProcessor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class MemberInterestProcessor implements ItemProcessor<MemberInterestInput, MemberInterest> {

    private Long batchId;
    public MemberInterestProcessor(Long batchId) {
        this.batchId = batchId;
    }

    @Override
    public MemberInterest process(MemberInterestInput item) throws Exception {
        Long memberId = item.memberId();
        List<PurchaseRecord> purchases = item.purchaseRecord();
        List<BehaviorRecord> behaviors = item.behaviorRecords();
        Map<BrandCategory, Long> scores = new HashMap<>();


        // 첫번째 인자 : Key 값 두번째 인자 : 어떻게 값을 모을 정하는 Collector
        Map<BrandCategory, Long> purchaseCounts = purchases.stream()
                .collect(Collectors.groupingBy(
                        purchase -> new BrandCategory(purchase.brandId(), purchase.category()),
                        Collectors.counting()
                ));

        Map<EventGroup, Long> eventCounts = behaviors.stream()
                .collect(Collectors.groupingBy(
                        event -> new EventGroup(event.eventType(), event.brandId(), event.category()),
                        Collectors.counting()
                ));

        // 구매 내역에서의 스코어 계산
        purchaseCounts.forEach((key, count) ->
                scores.merge(key, count * 5L, Long::sum));
        // 이벤트 내역에서의 스코어 계산
        eventCounts.forEach((key, count) -> {
            // 사용자가 상품 조회 이벤트에서만 일단 점수 매기기 - 검색에 대한 부분은 점수매기기 제거
            if (key.type() == EventType.PRODUCT_VIEW) {
                BrandCategory brandCategory = new BrandCategory(key.brandId(), key.category());

                scores.merge(brandCategory, count * 3L, Long::sum);
            }
        });

        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> MemberInterest.create(batchId, memberId, entry.getKey()))
                .orElse(null);

    }
}