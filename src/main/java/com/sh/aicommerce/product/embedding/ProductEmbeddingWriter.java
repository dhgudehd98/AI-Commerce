package com.sh.aicommerce.product.embedding;

import com.sh.aicommerce.entity.Product;
import com.sh.aicommerce.entity.ProductEmbedding;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductEmbeddingWriter {

    private final EntityManager entityManager;
    private final ProductEmbeddingRepository repository;

    @Transactional
    public void save(long productId, String modelName, float[] vector) {
        Product product = entityManager.getReference(Product.class, productId);
        repository.save(ProductEmbedding.create(product, modelName, vector));
    }
}
