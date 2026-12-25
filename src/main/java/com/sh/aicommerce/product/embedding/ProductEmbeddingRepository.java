package com.sh.aicommerce.product.embedding;

import com.sh.aicommerce.entity.Product;
import com.sh.aicommerce.entity.ProductEmbedding;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductEmbeddingRepository extends JpaRepository<ProductEmbedding, Long> {

    @Query("""
            select p.id
            from Product p
            where p.id > :afterId
              and not exists (select e.productId from ProductEmbedding e where e.productId = p.id)
            order by p.id
            """)
    List<Long> findMissingProductIds(@Param("afterId") long afterId, Pageable pageable);

    @Query("""
            select distinct p
            from Product p
            join fetch p.brand
            left join fetch p.tags
            where p.id in :productIds
            order by p.id
            """)
    List<Product> findEmbeddingInputs(@Param("productIds") List<Long> productIds);
}
