package com.sh.aicommerce.product.embedding;

import com.sh.aicommerce.common.exception.product.ProductException;
import com.sh.aicommerce.entity.Product;
import com.sh.aicommerce.enums.product.ProductCategory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.openai.OpenAiEmbeddingProperties;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ProductEmbeddingBackfillService {

    private final ProductEmbeddingRepository repository;
    private final ProductEmbeddingWriter writer;
    private final EmbeddingModel embeddingModel;
    private final String modelName;

    public ProductEmbeddingBackfillService(
            ProductEmbeddingRepository repository,
            ProductEmbeddingWriter writer,
            EmbeddingModel embeddingModel,
            OpenAiEmbeddingProperties embeddingProperties
    ) {
        this.repository = repository;
        this.writer = writer;
        this.embeddingModel = embeddingModel;
        this.modelName = embeddingProperties.getOptions().getModel();
    }

    public long backfillPage(long afterId, int pageSize) {
        List<Long> productIds = repository.findMissingProductIds(afterId, PageRequest.of(0, pageSize));
        if (productIds.isEmpty()) {
            return 0L;
        }

        int saved = 0;
        for (Product product : repository.findEmbeddingInputs(productIds)) {
            try {
                float[] vector = embeddingModel.embed(toEmbeddingInput(product));
                if (vector == null || vector.length == 0) {
                    throw new ProductException("상품 임베딩 응답이 비어 있습니다.");
                }
                writer.save(product.getId(), modelName, vector);
                saved++;
            } catch (RuntimeException e) {
                log.warn("[추천용 상품 임베딩 생성 실패] productId={}", product.getId(), e);
            }
        }
        log.info("[추천용 상품 임베딩 처리] requested={} saved={}", productIds.size(), saved);
        return productIds.get(productIds.size() - 1);
    }

    private String toEmbeddingInput(Product product) {
        return """
                상품명: %s
                카테고리: %s
                하위 카테고리: %s
                태그: %s
                브랜드: %s
                """.formatted(
                product.getBaseProductName(),
                displayCategory(product.getProductCategory()),
                product.getSubCategory() == null ? "" : product.getSubCategory().getDisplayName(),
                String.join(", ", product.getTags()),
                product.getBrand().getBrandName()
        );
    }

    private String displayCategory(ProductCategory category) {
        return switch (category) {
            case OUTER -> "아우터";
            case SHOES -> "신발";
            case CONSULTATION -> "상의";
            case BOTTOMS -> "하의";
            case ACCESSORIES -> "액세서리";
            case HAT -> "모자";
        };
    }
}
