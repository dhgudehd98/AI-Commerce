package com.sh.aicommerce.recommendation.dto;

public interface RecommendationProductProjection {
    Long getProductId();
    Long getVariantId();
    String getVariantName();
    Long getBrandId();
    String getBrandName();
    Integer getPrice();
    String getImageUrl();
    int getRanking();
}
