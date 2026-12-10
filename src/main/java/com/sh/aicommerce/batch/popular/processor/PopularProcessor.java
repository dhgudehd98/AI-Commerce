package com.sh.aicommerce.batch.popular.processor;

import com.sh.aicommerce.batch.popular.dto.*;
import com.sh.aicommerce.entity.PopularProduct;
import org.springframework.batch.item.ItemProcessor;

public class PopularProcessor implements ItemProcessor<PopularProductCandidate, PopularProduct> {

    private Long batchId;
    public PopularProcessor(Long batchId) {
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
    public PopularProduct process(PopularProductCandidate productCandidate) throws Exception {

        // rank에 대한 점수를 매기는 것이 아닌 점수에 대한 값만 계산

        PopularProduct candidate = PopularProduct.create(
                batchId,
                productCandidate.productId(),
                productCandidate.category(),
                productCandidate.brandId(),
                productCandidate.purchaseCount() * 5 + productCandidate.viewCount() * 3
        );

        return candidate;


    }
}