package com.sh.aicommerce.batch.recommendation.dto;

import com.sh.aicommerce.enums.product.ProductCategory;

public record PurchaseRecord(
        Long memberId,
        Long brandId,
        ProductCategory category
){
}