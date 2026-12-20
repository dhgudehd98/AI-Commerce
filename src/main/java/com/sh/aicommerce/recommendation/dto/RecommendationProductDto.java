package com.sh.aicommerce.recommendation.dto;

public record RecommendationProductDto(
        Long productId,
        Long variantId,
        String variantName,
        Long brandId,
        String brandName,
        Integer price,
        String imageUrl,
        int ranking
) {
    public static RecommendationProductDto from(RecommendationProductProjection item) {
        return new RecommendationProductDto(item.getProductId(), item.getVariantId(), item.getVariantName(),
                item.getBrandId(), item.getBrandName(), item.getPrice(), item.getImageUrl(), item.getRanking());
    }
}
