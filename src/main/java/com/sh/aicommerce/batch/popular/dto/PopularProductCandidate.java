package com.sh.aicommerce.batch.popular.dto;

import com.sh.aicommerce.enums.product.ProductCategory;

public record PopularProductCandidate(
        Long productId,
        ProductCategory category,
        Long brandId,
        long purchaseCount, //구매한 상품 수
        long viewCount //
) {
}
