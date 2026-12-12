package com.sh.aicommerce.product.repository;

import com.sh.aicommerce.enums.product.ProductCategory;
import com.sh.aicommerce.enums.product.ProductSubCategory;
import com.sh.aicommerce.product.dto.response.ProductResponseDto;

import java.util.List;

public interface ProductRepositoryQuery {

    List<ProductResponseDto> findProductByCategory(
            ProductCategory category, Long lastId, Integer lastPrice, boolean priceDescending
    );
    List<ProductResponseDto> findProductByCategory(
            ProductCategory category, Long lastId, Integer lastPrice, boolean priceDescending,
            ProductSubCategory subCategory
    );
}
