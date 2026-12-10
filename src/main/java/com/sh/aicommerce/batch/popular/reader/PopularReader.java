package com.sh.aicommerce.batch.popular.reader;

import com.sh.aicommerce.batch.popular.dto.PopularProductCandidate;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamReader;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class PopularReader implements ItemStreamReader<PopularProductCandidate> {

    private static final String CHECKPOINT_KEY = "productCandidate.lastProductId";

    private final RecommendationCandidateRepository candidateRepository;
    private final LocalDateTime fromAt;
    private final LocalDateTime toAt;
    private final int pageSize;

    private Iterator<PopularProductCandidate> currentPage = Collections.emptyIterator();
    private long lastProductId;

    public PopularReader(
            RecommendationCandidateRepository candidateRepository,
            LocalDateTime fromAt,
            LocalDateTime toAt,
            int pageSize
    ) {
        this.candidateRepository = candidateRepository;
        this.fromAt = fromAt;
        this.toAt = toAt;
        this.pageSize = pageSize;
    }

    @Override
    public void open(ExecutionContext executionContext) {
        lastProductId = executionContext.getLong(CHECKPOINT_KEY, 0L);
        currentPage = Collections.emptyIterator();
    }

    @Override
    public PopularProductCandidate read() {
        if (!currentPage.hasNext()) {
            currentPage = nextPage().iterator();
        }

        if (!currentPage.hasNext()) {
            return null;
        }

        PopularProductCandidate candidate = currentPage.next();
        lastProductId = candidate.productId();
        return candidate;
    }

    private List<PopularProductCandidate> nextPage() {

        List<Long> productIds = candidateRepository.findActiveProductIds(fromAt, toAt, pageSize, lastProductId);

        if(productIds.isEmpty())
            return List.of();

        return candidateRepository.findProductCandidate(fromAt, toAt, productIds);
    }

    @Override
    public void update(ExecutionContext executionContext) {
        executionContext.putLong(CHECKPOINT_KEY, lastProductId);
    }
}
