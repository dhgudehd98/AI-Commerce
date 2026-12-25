package com.sh.aicommerce.recommendation.service;

import com.sh.aicommerce.cluster.repository.ClusterRecommendationCandidateRepository;
import com.sh.aicommerce.entity.RecommendationPublication;
import com.sh.aicommerce.popularProduct.repository.PopularProductRepository;
import com.sh.aicommerce.recommendCandidate.repository.RecommendationPublicationRepository;
import com.sh.aicommerce.recommendation.dto.RecommendationProductDto;
import com.sh.aicommerce.redis.reocmmend.ClusterRecommendationRedisRepository;
import com.sh.aicommerce.redis.reocmmend.PopularProductRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ClusterRecommendationRedisRepository recommendationRedisRepository;
    private final ClusterRecommendationCandidateRepository candidateRepository;
    private final RecommendationPublicationRepository publicationRepository;
    private final PopularProductRepository popularProductRepository;
    private final PopularProductRedisRepository popularProductRedisRepository;

    public List<RecommendationProductDto> getRecommendProductCandidates(Long memberId) {

        // 로그인한 회원이 아니라면 전체 인기상품 10개 추천
        if (memberId == null) {
            return getPopularProducts();
        }
        return candidateRepository.findActiveCluster(RecommendationPublication.CLUSTER_RECOMMENDATION_ID, memberId)
                .map(cluster -> getClusterCandidates(cluster.getActiveBatchId(), cluster.getClusterId()))
                .filter(products -> !products.isEmpty())
                .orElseGet(this::getPopularProducts);
    }

    private List<RecommendationProductDto> getClusterCandidates(Long batchId, int clusterId) {
        return recommendationRedisRepository.get(batchId, (long) clusterId)
                .orElseGet(() -> {
                    var products = candidateRepository.findRankedProducts(batchId, clusterId)
                            .stream().map(RecommendationProductDto::from).toList();
                    if (!products.isEmpty()) {
                        recommendationRedisRepository.save(batchId, (long) clusterId, products);
                    }
                    return products;
                });
    }

    private List<RecommendationProductDto> getPopularProducts() {
        return publicationRepository.findActiveBatchId(RecommendationPublication.POPULAR_PRODUCT_ID)
                .map(this::getPopularProductCandidates)
                .orElseGet(List::of);
    }

    private List<RecommendationProductDto> getPopularProductCandidates(Long batchId) {
        return popularProductRedisRepository.get(batchId)
                .orElseGet(() -> {
                    var products = popularProductRepository.findPopularProductByBatchId(batchId)
                            .stream().map(RecommendationProductDto::from).toList();
                    if (!products.isEmpty()) {
                        popularProductRedisRepository.save(batchId, products);
                    }
                    return products;
                });
    }
}
