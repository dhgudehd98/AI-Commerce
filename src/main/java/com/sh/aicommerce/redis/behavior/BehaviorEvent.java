package com.sh.aicommerce.redis.behavior;

import com.sh.aicommerce.common.exception.recommendation.BehaviorEventException;
import com.sh.aicommerce.behavior.dto.BehaviorEventRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class BehaviorEvent {

    private final StringRedisTemplate redisTemplate;
    private static final String STREAM_NAME = "user:behavior:event";

    public void setBehaviorEvent(BehaviorEventRequestDto dto) {
        log.info("상요자 이벤트 발생 : 상품 검색");
        log.info(dto.toString());

        Map<String, String> fields = new HashMap<>(Map.of(
                "eventId", dto.getEventId().toString(),
                "eventType", dto.getEventType().name(),
                "memberId", dto.getMemberId().toString(),
                "occurredAt", dto.getOccurredAt().toString()
        ));

        switch (dto.getEventType()) {
            case PRODUCT_SEARCH -> fields.put("keyword", requiredPayloadValue(dto, "keyword"));
            case PRODUCT_VIEW -> fields.put("variantId", requiredPayloadValue(dto, "variantId"));
            default -> throw new BehaviorEventException("지원하지 않는 사용자 이벤트 타입 ");
        }

        for (String key : fields.keySet()) {
            System.out.print("key : " + key + " value : " + fields.get(key));
            System.out.println();
        }

        redisTemplate.opsForStream().add(STREAM_NAME, fields);
    }

    private String requiredPayloadValue(BehaviorEventRequestDto dto, String key) {
        Object value = dto.getPayload() == null ? null : dto.getPayload().get(key);

        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("필수 행동 이벤트 필드 누락: " + key);
        }

        return value.toString();
    }
}