package com.sh.aicommerce.recommendation.dto;

public record ClusterRecommendationCacheDto(
        Long productId,
        Long variantId,
        String variantName,
        Long brandId,
        String brandName,
        Integer price,
        String imageUrl,
        int ranking
) {
}
