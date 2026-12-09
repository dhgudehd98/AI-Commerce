package com.sh.aicommerce.batch.recommendation.writer;

import com.sh.aicommerce.entity.MemberInterest;
import com.sh.aicommerce.entity.RecommendationCandidate;
import com.sh.aicommerce.memberInterest.repository.MemberInterestRepository;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationCandidateRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

public class CandidateWriter implements ItemWriter<RecommendationCandidate> {

    private final RecommendationCandidateRepository candidateRepository;

    public CandidateWriter(RecommendationCandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void write(Chunk<? extends RecommendationCandidate> chunk) throws Exception {
        candidateRepository.saveAll(chunk.getItems());
    }
}