package com.sh.aicommerce.behavior;


import com.sh.aicommerce.behavior.redis.BehaviorEventStreamConsumer;
import com.sh.aicommerce.behavior.service.BehaviorEventService;
import com.sh.aicommerce.entity.MemberBehaviorEvent;
import com.sh.aicommerce.enums.behavior.EventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BehaviorEventScheduler {
    private final BehaviorEventStreamConsumer eventConsumer;
    private final BehaviorEventService eventService;


//    @Scheduled(cron = "*/10 * * * * *")
    public void getBehaviorEvents() {
        log.debug("[행동 이벤트 신규 적재 시작]");

        List<MapRecord<String, String, String>> records = eventConsumer.readNewBehaviorEvents();

        if(records.isEmpty())
            return;

        List<MemberBehaviorEvent> events = records.stream()
                .map(this::toEntity)
                .toList();
        try {
            saveAndAckBehaviorEvent(events, records);
            log.debug("[행동 이벤트 신규 적재 DB 저장 요청] count={}", events.size());
            eventService.saveBehaviorEvent(events);
            log.info("[행동 이벤트 신규 적재 DB 커밋 완료] count={}", events.size());
            // DB에 저장 후 , ACK 처리
            eventConsumer.ackBehaviorEvents(records);
        } catch (Exception e) {
            log.error("[행동 이벤트 신규 적재 실패] count={}", records.size(), e);
        }

    }

//    @Scheduled
    public void getPendingBehaviorEvents() {
        log.debug("[행동 이벤트 pending 재처리 시작]");
        List<MapRecord<String, String, String>> records = eventConsumer.readPendingBehaviorEvents();

        if(records.isEmpty())
            return;

        List<MemberBehaviorEvent> events = records.stream()
                .map(this::toEntity)
                .toList();

        try {
            saveAndAckBehaviorEvent(events, records);
        } catch (Exception e) {
            log.error("[행동 이벤트 pending 재처리 실패] count={}", records.size(), e);
        }


    }

    private void saveAndAckBehaviorEvent(List<MemberBehaviorEvent> events, List<MapRecord<String, String, String>> records) {

        if(events.isEmpty() || events == null)
            return;

        if (records.isEmpty() || records == null)
            return;

        try {
            log.debug("[행동 이벤트 DB 저장 요청] count={}", events.size());
            eventService.saveBehaviorEvent(events);
            log.info("[행동 이벤트 DB 커밋 완료] count={}", events.size());
            eventConsumer.ackBehaviorEvents(records);
        } catch (Exception e) {
            log.error("[행동 이벤트 저장 또는 ACK 실패] count={}, firstRecordId={}",
                    records.size(), records.get(0).getId(), e);
        }

    }


    private MemberBehaviorEvent toEntity(MapRecord<String, String, String> records) {
        Map<String, String> fields = records.getValue();

        String eventId = fields.get("eventId");
        Long memberId = Long.parseLong(fields.get("memberId"));
        LocalDateTime occurredAt = LocalDateTime.parse(fields.get("occurredAt"));

        log.debug("[행동 이벤트 변환] recordId={}, eventId={}, eventType={}",
                records.getId(), eventId, fields.get("eventType"));


        return switch (EventType.valueOf(fields.get("eventType"))) {
            case PRODUCT_SEARCH->
                    MemberBehaviorEvent.searchedEvent(eventId, memberId, occurredAt, fields.get("keyword"));
            case PRODUCT_VIEW ->
                    MemberBehaviorEvent.viewedEvent(eventId, memberId, occurredAt, Long.parseLong(fields.get("variantId")));
            default -> throw new IllegalArgumentException(
                    "지원하지 않는 이벤트 유형: " + fields.get("eventType"));
        };
    }
}