package com.sh.aicommerce.recommendation.service;

import com.sh.aicommerce.cluster.repository.ClusterRecommendationCandidateRepository;
import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.recommendation.dto.ClusterRecommendationCacheDto;
import com.sh.aicommerce.redis.reocmmend.ClusterRecommendationRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ClusterRecommendationRedisRepository recommendationRedisRepository;
    private final ClusterRecommendationCandidateRepository candidateRepository;

    public List<ClusterRecommendationCacheDto> getRecommendProductCandidates(Long memberId) {
        return candidateRepository.findActiveCluster(RecommendationPublication.CLUSTER_RECOMMENDATION_ID, memberId)
                .map(cluster -> getClusterCandidates(cluster.getActiveBatchId(), cluster.getClusterId()))
                .orElseGet(List::of);
    }

    private List<ClusterRecommendationCacheDto> getClusterCandidates(Long batchId, int clusterId) {
        return recommendationRedisRepository.get(batchId, (long) clusterId)
                .orElseGet(() -> {
                    var candidates = candidateRepository.findRankedProducts(batchId, clusterId)
                            .stream()
                            .map(item -> new ClusterRecommendationCacheDto(
                                    item.getProductId(), item.getVariantId(), item.getVariantName(),
                                    item.getBrandId(), item.getBrandName(), item.getPrice(),
                                    item.getImageUrl(), item.getRanking()))
                            .toList();
                    recommendationRedisRepository.save(batchId, (long) clusterId, candidates);
                    return candidates;
                });
    }
}
