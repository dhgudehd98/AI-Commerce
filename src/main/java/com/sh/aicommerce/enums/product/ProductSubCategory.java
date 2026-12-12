package com.sh.aicommerce.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductSubCategory {
    WINDBREAKER(ProductCategory.OUTER, "바람막이"),
    SHORT_PADDED_JACKET(ProductCategory.OUTER, "숏패딩"),
    LIGHTWEIGHT_PADDED_JACKET(ProductCategory.OUTER, "경량패딩"),
    HOODIE(ProductCategory.CONSULTATION, "후드"),
    CARDIGAN(ProductCategory.CONSULTATION, "가디건"),
    SHIRT(ProductCategory.CONSULTATION, "셔츠"),
    SOCCER_JERSEY(ProductCategory.CONSULTATION, "축구 유니폼"),
    DENIM_PANTS(ProductCategory.BOTTOMS, "데님팬츠"),
    TRAINING_PANTS(ProductCategory.BOTTOMS, "트레이닝 팬츠"),
    SNEAKERS(ProductCategory.SHOES, "스니커즈"),
    RUNNING_SHOES(ProductCategory.SHOES, "러닝화"),
    ATHLETIC_SHOES(ProductCategory.SHOES, "운동화");

    private final ProductCategory parentCategory;
    private final String displayName;
}
