package com.sh.aicommerce.batch.recommendation.dto;

import com.sh.aicommerce.enums.product.ProductCategory;

public record BrandCategory(
        Long brandId,
        ProductCategory category
) {
}
