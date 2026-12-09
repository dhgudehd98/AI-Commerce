package com.sh.aicommerce.batch.recommendation.dto;

import com.sh.aicommerce.enums.product.ProductCategory;

public record GenerateProductCandidate(
        Long productId,
        ProductCategory category,
        Long brandId,
        long purchaseCount, //구매한 상품 수
        long viewCount //
) {
}
