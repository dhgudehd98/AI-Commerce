package com.sh.aicommerce.batch.popular.writer;

import com.sh.aicommerce.entity.RecommendationCandidate;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

public class PopularWriter implements ItemWriter<RecommendationCandidate> {

    private final RecommendationCandidateRepository candidateRepository;

    public PopularWriter(RecommendationCandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void write(Chunk<? extends RecommendationCandidate> chunk) throws Exception {
        candidateRepository.saveAll(chunk.getItems());
    }
}