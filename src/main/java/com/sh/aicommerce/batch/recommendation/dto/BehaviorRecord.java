package com.sh.aicommerce.batch.recommendation.dto;

import com.sh.aicommerce.enums.behavior.EventType;
import com.sh.aicommerce.enums.product.ProductCategory;

public record BehaviorRecord (
        EventType eventType,
        ProductCategory category,
        Long memberId,
        Long variantId,
        Long brandId,
        String keyword
){
}