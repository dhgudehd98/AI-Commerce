package com.sh.aicommerce.product.repository;

import com.sh.aicommerce.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    Optional<ProductVariant> findByIdAndProductId(Long productVariantId, Long id);

    @Query(
    """
    select pv 
    from ProductVariant pv
    where pv.id=:variantId
    """
    )
    Optional<ProductVariant> findWithProductById(@Param("variantId")Long variantId);


    @Query("""
            select v
            from ProductVariant v
            join fetch v.product p
            join fetch p.brand
            left join fetch v.images
            where v.id = :variantId
              and v.productVariantStatus in ('ON_SALE', 'SOLD_OUT')
            """)
    Optional<ProductVariant> findByIdForDetail(@Param("variantId") Long variantId);

    @Query("""
            select v
            from ProductVariant v
            left join fetch v.images
            where v.product.id = :productId
              and v.id <> :variantId
              and v.productVariantStatus in ('ON_SALE', 'SOLD_OUT')
            order by v.id
            """)
    List<ProductVariant> findOtherVisibleVariants(
            @Param("productId") Long productId, @Param("variantId") Long variantId
    );
}
