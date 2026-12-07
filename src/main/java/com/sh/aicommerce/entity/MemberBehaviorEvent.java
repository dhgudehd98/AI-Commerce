package com.sh.aicommerce.entity;

import com.sh.aicommerce.enums.behavior.EventType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "member_behavior_event")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
@AllArgsConstructor
public class MemberBehaviorEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "behavior_id")
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    private String keyword;

    @Column(name = "variant_id")
    private Long variantId;

    public static MemberBehaviorEvent searchedEvent(String eventId, Long memberId, LocalDateTime occurredAt, String keyword) {
        return MemberBehaviorEvent.builder()
                .eventId(eventId)
                .eventType(EventType.PRODUCT_SEARCH)
                .memberId(memberId)
                .occurredAt(occurredAt)
                .keyword(keyword)
                .build();
    }

    public static MemberBehaviorEvent viewedEvent(String eventId, Long memberId, LocalDateTime occurredAt, Long variantId) {
        return MemberBehaviorEvent.builder()
                .eventId(eventId)
                .eventType(EventType.PRODUCT_VIEW)
                .memberId(memberId)
                .occurredAt(occurredAt)
                .variantId(variantId)
                .build();
    }


}