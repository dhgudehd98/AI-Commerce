package com.sh.aicommerce.behavior.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class BehaviorEventStreamConsumer implements ApplicationRunner {
    private final StringRedisTemplate stringRedisTemplate;
    private static final String STREAM_NAME = "user:behavior:event";
    private static final String GROUP_NAME = "behaviorEvent-group";

    private static final String DEAD_LETTER_STREAM = "user:behavior:event:dlq";
    private static final long MAX_DELIVERIES = 4;

    @Value("${redis.stream.behavior.event.consumer-name}")
    private String consumerName;
    private static final Duration MIN_IDLE_TIME = Duration.ofMinutes(30);

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initBehaviorEventStream();
    }

    private void initBehaviorEventStream() {
        try {
            log.info("[행동 이벤트 그룹 초기화 시작] stream={}, group={}, consumer={}",
                    STREAM_NAME, GROUP_NAME, consumerName);
            stringRedisTemplate.opsForStream()
                    .createGroup(STREAM_NAME, ReadOffset.from("0"), GROUP_NAME);
            log.info("[행동 이벤트 그룹 생성 완료] stream={}, group={}", STREAM_NAME, GROUP_NAME);
        } catch (Exception e) {
            if (isBusyGroupException(e)) {
                log.info("[행동 이벤트 기존 그룹 사용] stream={}, group={}", STREAM_NAME, GROUP_NAME);
                return;
            }

            log.error("[행동 이벤트 그룹 생성 실패] stream={}, group={}", STREAM_NAME, GROUP_NAME, e);
            throw e;
        }
    }

    // 실제로 Redis에 저장된 데이터를 읽는 과정
    public List<MapRecord<String,String,String>> readNewBehaviorEvents() {
        /**
         * stringRedisTemplate.stream() : Stream 명령을 실행할 객체를 가져오는 호출
         * 워커 : Group안에 존재하는 Consumer
         * - 한번도 Consumer가 가져가지 않은 데이터를 가져옴.
         * read() : 소비자 그룹에서 한번도 전달되지 않은 이벤트만 읽음.
         * - ACK가 이미 날려졌거나, 데이터를 처리하는 과정에서 실패해서 PendingList에 적재된 데이터는 읽지 않음.
         */
        // Stream 명
        StreamOperations<String, String, String> stream = stringRedisTemplate.opsForStream();

        List<MapRecord<String, String, String>> records = stream.read(
                Consumer.from(GROUP_NAME, consumerName),
                StreamReadOptions.empty().count(100),
                StreamOffset.create(STREAM_NAME, ReadOffset.lastConsumed()));

        log.debug("[행동 이벤트 신규 조회 완료] count={}", records == null ? 0 : records.size());
        return records == null ? List.of() : records;
    }

    public List<MapRecord<String, String, String>> readPendingBehaviorEvents() {
        StreamOperations<String, String, String> stream = stringRedisTemplate.opsForStream();
        PendingMessages messages = stream.pending(
                STREAM_NAME, GROUP_NAME, Range.unbounded(), 100L);

        log.debug("[행동 이벤트 pending 조회 완료] count={}", messages == null ? 0 : messages.size());
        if (messages == null || messages.isEmpty()) {
            return List.of();
        }

        List<MapRecord<String, String, String>> pendingRecords = new ArrayList<>();

        for (PendingMessage message : messages) {
            if (message.getElapsedTimeSinceLastDelivery().compareTo(MIN_IDLE_TIME) < 0) {
                continue;
            }

            List<MapRecord<String, String, String>> claimed = stream.claim(
                    STREAM_NAME, GROUP_NAME, consumerName, MIN_IDLE_TIME, message.getId());

            if (claimed == null || claimed.isEmpty()) {
                continue;
            }

            if (message.getTotalDeliveryCount() >= MAX_DELIVERIES) {
                log.warn("[행동 이벤트 재시도 한도 도달] recordId={}, deliveryCount={}",
                        message.getId(), message.getTotalDeliveryCount());
                for (var record : claimed) {
                    moveToDeadLetterStream(stream, record);
                }
                continue;
            }

            pendingRecords.addAll(claimed);
        }

        log.debug("[행동 이벤트 pending 재처리 대상 조회 완료] count={}", pendingRecords.size());
        return pendingRecords;
    }

    private void moveToDeadLetterStream(
            StreamOperations<String, String, String> stream,
            MapRecord<String, String, String> record)
    {
        Map<String, String> fields = new HashMap<>(record.getValue());
        fields.put("sourceRecordId", record.getId().getValue());
        fields.put("failureReason", "RETRY_LIMIT_EXCEED");

        RecordId dlqId = stream.add(DEAD_LETTER_STREAM, fields);

        if (dlqId == null)
            throw new IllegalStateException(
                    "행동 이벤트 DLQ 저장 실패. recordId=" + record.getId().getValue());


        ackBehaviorEvents(List.of(record));
        log.warn("[행동 이벤트 DLQ 이동] sourceRecordId={}, deadLetterId={}",
                record.getId().getValue(), dlqId.getValue());
    }


    public void ackBehaviorEvents(List<MapRecord<String, String, String>> records) {
        if(records.isEmpty()) return;

        RecordId[] ids = records.stream()
                .map(record -> record.getId())
                .toArray(RecordId[]::new);

        Long acknowledgedCount = stringRedisTemplate.opsForStream().acknowledge(STREAM_NAME, GROUP_NAME, ids);
        log.info("[행동 이벤트 ACK 결과] requested={}, acknowledged={}", ids.length, acknowledgedCount);
    }

    private boolean isBusyGroupException(Throwable exception) {
        Throwable current = exception;

        while (current != null) {
            String message = current.getMessage();

            if (message != null && message.contains("BUSYGROUP")) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

}
