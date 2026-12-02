package com.sh.aicommerce.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProductResponseDto {

    private Long variantId;
    private String variantName;
    private Long brandId;
    private String brandName;
    private Integer price;
    private String imageUrl;

}
