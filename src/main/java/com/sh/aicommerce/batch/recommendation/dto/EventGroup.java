package com.sh.aicommerce.batch.recommendation.dto;

import com.sh.aicommerce.enums.behavior.EventType;
import com.sh.aicommerce.enums.product.ProductCategory;

public record EventGroup (
        EventType type,
        Long brandId,
        ProductCategory category
){
}