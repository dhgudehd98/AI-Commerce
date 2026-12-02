package com.sh.aicommerce.product.dto.response;

import com.sh.aicommerce.enums.product.ProductCategory;
import com.sh.aicommerce.enums.product.ProductImageType;
import com.sh.aicommerce.enums.product.ProductVariantStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ProductVariantDetailResponseDto(
        Long productId,
        Long variantId,
        String productName,
        ProductCategory category,
        String description,
        String modelNumber,
        String color,
        Integer price,
        ProductVariantStatus status,
        BrandInfo brand,
        List<Image> images,
        List<ColorVariant> otherVariants,
        List<Option> options,
        ReviewSummary reviewSummary,
        List<ReviewItem> reviews
) {
    public record BrandInfo(Long brandId, String brandName, String imageUrl) {
    }

    public record Image(String imageUrl, ProductImageType imageType, Integer displayOrder) {
    }

    public record ColorVariant(Long variantId, String color, String imageUrl) {
    }

    public record Option(Long optionId, String size, int price, boolean purchasable) {
    }

    public record ReviewSummary(long count, Double averageRating) {
    }

    public record ReviewItem(Long reviewId, Integer rating, String content, String purchasedSize, LocalDateTime createdAt) {
    }
}
