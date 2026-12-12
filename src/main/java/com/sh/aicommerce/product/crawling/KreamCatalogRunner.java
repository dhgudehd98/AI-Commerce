package com.sh.aicommerce.product.crawling;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@ConditionalOnProperty(name = "kream.crawl.enabled", havingValue = "true")
class KreamCatalogRunner implements ApplicationRunner {
    private final int limit;
    private final boolean headless;
    private final String category;

    KreamCatalogRunner(
            @Value("${kream.crawl.limit:" + KreamCatalogCrawler.DEFAULT_LIMIT + "}") int limit,
            @Value("${kream.crawl.headless:false}") boolean headless,
            @Value("${kream.crawl.category:}") String category
    ) {
        this.limit = limit;
        this.headless = headless;
        this.category = category;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException, InterruptedException {
        KreamCatalogCrawler.crawl(limit, headless, category);
    }
}
