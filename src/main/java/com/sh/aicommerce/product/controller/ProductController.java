package com.sh.aicommerce.product.controller;

import com.sh.aicommerce.product.dto.request.ProductCreateRequestDto;
import com.sh.aicommerce.product.dto.response.ProductResponseDto;
import com.sh.aicommerce.product.dto.response.ProductVariantDetailResponseDto;
import com.sh.aicommerce.enums.product.ProductCategory;
import com.sh.aicommerce.enums.product.ProductSubCategory;
import com.sh.aicommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    // 상품 등록
    @PostMapping("")
    public ResponseEntity<?> createProduct(
            @Valid @RequestBody List<ProductCreateRequestDto> dto) {
        return ResponseEntity.ok(productService.createProduct(dto));
    }

    // 상품 삭제
    @DeleteMapping("{variantId}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long variantId
    ) {
        return ResponseEntity.ok(productService.deleteProduct(variantId));
    }

    @GetMapping("/category/ALL")
    public List<ProductResponseDto> getAllProducts(
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false) Integer lastPrice,
            @RequestParam(required = false) String sort
    ) {
        return productService.getAllProducts(lastId, lastPrice, sort);
    }

    @GetMapping("/category/{category}")
    public List<ProductResponseDto> getProductByCategory(
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false) Integer lastPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) ProductSubCategory subCategory,
            @PathVariable ProductCategory category
    ) {
        return productService.getProductByCategory(category, lastId, lastPrice, sort, subCategory);
    }

    @GetMapping({"/detail/{variantId}", "/{variantId}"})
    public ProductVariantDetailResponseDto getProductDetail(
            @PathVariable("variantId") Long variantId,
            Authentication authentication
    ) {
        Long memberId = authentication != null ? (Long) authentication.getPrincipal() : null;
        return productService.getProductDetail(memberId, variantId);
    }
}
