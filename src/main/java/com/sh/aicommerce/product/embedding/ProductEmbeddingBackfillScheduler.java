package com.sh.aicommerce.product.embedding;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductEmbeddingBackfillScheduler {

    private final ProductEmbeddingBackfillService backfillService;
    private final int pageSize;

    public ProductEmbeddingBackfillScheduler(
            ProductEmbeddingBackfillService backfillService,
            @Value("${product.embedding.backfill.page-size:25}") int pageSize
    ) {
        this.backfillService = backfillService;
        this.pageSize = pageSize;
    }

    @Scheduled(cron = "0 58 22 * * *", zone = "Asia/Seoul")
    public void backfill() {
        long afterId = 0L;
        do {
            afterId = backfillService.backfillPage(afterId, pageSize);
        } while (afterId != 0L);
    }
}
