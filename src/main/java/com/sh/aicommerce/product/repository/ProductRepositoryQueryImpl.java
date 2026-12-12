package com.sh.aicommerce.product.repository;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.sh.aicommerce.enums.product.ProductCategory;
import com.sh.aicommerce.enums.product.ProductSubCategory;
import com.sh.aicommerce.enums.product.ProductImageType;
import com.sh.aicommerce.enums.product.ProductVariantStatus;
import com.sh.aicommerce.product.dto.response.ProductResponseDto;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.sh.aicommerce.entity.QBrand.brand;
import static com.sh.aicommerce.entity.QProduct.product;
import static com.sh.aicommerce.entity.QProductImage.productImage;
import static com.sh.aicommerce.entity.QProductVariant.productVariant;

@Repository
public class ProductRepositoryQueryImpl implements ProductRepositoryQuery {

    private static final int PAGE_SIZE = 10;
    private final JPAQueryFactory queryFactory;

    public ProductRepositoryQueryImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public List<ProductResponseDto> findProductByCategory(
            ProductCategory category, Long lastId, Integer lastPrice, boolean priceDescending
    ) {
        return findProductByCategory(category, lastId, lastPrice, priceDescending, null);
    }

    @Override
    public List<ProductResponseDto> findProductByCategory(
            ProductCategory category, Long lastId, Integer lastPrice, boolean priceDescending,
            ProductSubCategory subCategory
    ) {
        OrderSpecifier<?>[] order = priceDescending
                ? new OrderSpecifier<?>[]{productVariant.price.desc(), productVariant.id.desc()}
                : new OrderSpecifier<?>[]{productVariant.id.desc()};

        return queryFactory
                .select(Projections.constructor(
                        ProductResponseDto.class,
                        productVariant.id,
                        productVariant.variantName,
                        brand.id,
                        brand.brandName,
                        productVariant.price,
                        productImage.imageUrl
                ))
                .from(productVariant)
                .join(productVariant.product, product)
                .join(product.brand, brand)
                .leftJoin(productVariant.images, productImage)
                .on(productImage.imageType.eq(ProductImageType.THUMBNAIL))
                .where(
                        category == null ? null : product.productCategory.eq(category),
                        subCategory == null ? null : product.subCategory.eq(subCategory),
                        productVariant.productVariantStatus.in(
                                ProductVariantStatus.ON_SALE, ProductVariantStatus.SOLD_OUT
                        ),
                        cursorCondition(lastId, lastPrice, priceDescending)
                )
                .orderBy(order)
                .limit(PAGE_SIZE)
                .fetch();
    }

    private BooleanExpression cursorCondition(Long lastId, Integer lastPrice, boolean priceDescending) {
        if (lastId == null) {
            return null;
        }
        BooleanExpression lowerId = productVariant.id.lt(lastId);
        if (!priceDescending) {
            return lowerId;
        }
        return productVariant.price.lt(lastPrice)
                .or(productVariant.price.eq(lastPrice).and(lowerId));
    }
}
