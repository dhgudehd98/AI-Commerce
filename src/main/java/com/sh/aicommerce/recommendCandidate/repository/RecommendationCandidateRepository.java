package com.sh.aicommerce.recommendCandidate.repository;

import com.sh.aicommerce.entity.RecommendationCandidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationCandidateRepository extends JpaRepository<RecommendationCandidate, Long> {
}
