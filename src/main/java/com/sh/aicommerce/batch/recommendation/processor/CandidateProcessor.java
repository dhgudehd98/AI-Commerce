package com.sh.aicommerce.batch.recommendation.processor;

import com.sh.aicommerce.batch.recommendation.dto.*;
import com.sh.aicommerce.entity.MemberInterest;
import com.sh.aicommerce.entity.RecommendationCandidate;
import com.sh.aicommerce.enums.behavior.EventType;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import org.springframework.batch.item.ItemProcessor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CandidateProcessor implements ItemProcessor<GenerateProductCandidate, RecommendationCandidate> {

    private Long batchId;
    public CandidateProcessor(Long batchId) {
        this.batchId = batchId;
    }

    /**
     * | 상품 ID | 카테고리 | 브랜드 ID | 구매 건수 | 상세 조회 건수 |
     * |---|---|---|---:|---:|
     * | 456 | SHOES | 45 | 3 | 20 |
     * | 789 | SHOES | 52 | 0 | 12 |
     *  Processor에 최종적으로 데이터가 전달 되는 구조
     */
    @Override
    public RecommendationCandidate process(GenerateProductCandidate productCandidate) throws Exception {

        // rank에 대한 점수를 매기는 것이 아닌 점수에 대한 값만 계산

        RecommendationCandidate candidate = RecommendationCandidate.create(
                batchId,
                productCandidate.productId(),
                productCandidate.category(),
                productCandidate.brandId(),
                productCandidate.purchaseCount() * 5 + productCandidate.viewCount() * 3
        );

        return candidate;


    }
}