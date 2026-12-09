package com.sh.aicommerce.batch.recommendation.reader;

import com.sh.aicommerce.batch.recommendation.dto.GenerateProductCandidate;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamReader;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class CandidateReader implements ItemStreamReader<GenerateProductCandidate> {

    private static final String CHECKPOINT_KEY = "productCandidate.lastProductId";

    private final RecommendationCandidateRepository candidateRepository;
    private final LocalDateTime fromAt;
    private final LocalDateTime toAt;
    private final int pageSize;

    private Iterator<GenerateProductCandidate> currentPage = Collections.emptyIterator();
    private long lastProductId;

    public CandidateReader(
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
    public GenerateProductCandidate read() {
        if (!currentPage.hasNext()) {
            currentPage = nextPage().iterator();
        }

        if (!currentPage.hasNext()) {
            return null;
        }

        GenerateProductCandidate candidate = currentPage.next();
        lastProductId = candidate.productId();
        return candidate;
    }

    private List<GenerateProductCandidate> nextPage() {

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
