package com.sh.aicommerce.redis.reocmmend;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sh.aicommerce.recommendation.dto.ClusterRecommendationCacheDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClusterRecommendationRedisRepository {

    private final StringRedisTemplate stringRedisTemplate;
    private static final Duration RECOMMEND_TTL = Duration.ofHours(24);
    private final ObjectMapper mapper;
    private static final String RECOMMEND_KEY = "recommendation:batch:v2:";

    private String generateKey(Long batchId, Long clusterId) {
        return RECOMMEND_KEY + batchId + ":" + clusterId;
    }

    public void save(Long batchId, Long clusterId, List<ClusterRecommendationCacheDto> products) {
        String key = generateKey(batchId, clusterId);

        try {
            String value = mapper.writeValueAsString(products);

            stringRedisTemplate.opsForValue()
                    .set(key, value, RECOMMEND_TTL);

        } catch (Exception e) {
            log.warn("[군집 추천 캐시 저장 실패] key = {}", key);
        }
    }

    public Optional<List<ClusterRecommendationCacheDto>> get(Long batchId, Long clusterId) {
        String key = generateKey(batchId, clusterId);

        try {
            String value = stringRedisTemplate.opsForValue().get(key);

            if(value == null)
                return Optional.empty();


            return Optional.of(
                    mapper.readValue(
                            value,
                            new TypeReference<List<ClusterRecommendationCacheDto>>() {}
                    )
            );
        } catch (Exception e) {
            log.warn("[군집 추천 캐시 조회 실패] key = {}", key, e);

            return Optional.empty();
        }
    }


}