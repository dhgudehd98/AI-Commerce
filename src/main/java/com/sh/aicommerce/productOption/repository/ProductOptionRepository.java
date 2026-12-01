package com.sh.aicommerce.productOption.repository;

import com.sh.aicommerce.entity.ProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {

    boolean existsBySku(String sku);

    int countBySku(String duplicatedSku);

    @Query("""
            select o
            from ProductOption o
            left join fetch o.inventories
            where o.productVariant.id = :variantId and o.status <> 'HIDDEN'
            order by o.id
            """)
    List<ProductOption> findVisibleOptionsForDetail(@Param("variantId") Long variantId);

    @Query(
    """
        select o
        from ProductOption o
        where o.id = :optionId
          and o.productVariant.product.id = :productId
          and o.productVariant.id = :variantId
          and o.status <> 'HIDDEN'
    """
    )
    Optional<ProductOption> findByProductIdAndNoHiddenProductOption(@Param("optionId") Long optionId, @Param("productId") Long productId , @Param("variantId") Long variantId);

    @Query(
    """
    select distinct o
    from ProductOption o
    join fetch o.productVariant v
    join fetch v.product p
    join fetch p.brand b
    left join fetch o.inventories i
    where v.id = :variantId and 
          o.id = :optionId and 
          v.productVariantStatus = 'ON_SALE' and 
          o.status = 'AVAILABLE'
    """
    )
    Optional<ProductOption> findWithProductVariantByVariantIdAndOptionId(@Param("variantId") Long variantId , @Param("optionId") Long optionId);
}
