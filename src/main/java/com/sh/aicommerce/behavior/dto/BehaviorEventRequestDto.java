package com.sh.aicommerce.behavior.dto;

import com.sh.aicommerce.enums.behavior.EventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BehaviorEventRequestDto {

    private String eventId;
    private EventType eventType;
    private Long memberId;
    private Map<String, String> payload;
    private LocalDateTime occurredAt;

    public static BehaviorEventRequestDto searchBehaviorEvent(Long memberId, String keyword) {
        return BehaviorEventRequestDto.builder()
                .eventId(String.valueOf(UUID.randomUUID()))
                .eventType(EventType.PRODUCT_SEARCH)
                .memberId(memberId)
                .payload(Map.of("keyword", keyword))
                .occurredAt(LocalDateTime.now())
                .build();
    }

    public static BehaviorEventRequestDto viewProductBehaviorEvent(Long memberId, Long variantId) {
        return BehaviorEventRequestDto.builder()
                .eventId(String.valueOf(UUID.randomUUID()))
                .eventType(EventType.PRODUCT_VIEW)
                .memberId(memberId)
                .payload(Map.of("variantId", String.valueOf(variantId)))
                .occurredAt(LocalDateTime.now())
                .build();
    }
}