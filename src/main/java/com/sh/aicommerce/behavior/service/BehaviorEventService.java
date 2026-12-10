package com.sh.aicommerce.behavior.service;

import com.sh.aicommerce.behavior.repository.BehaviorEventRepository;
import com.sh.aicommerce.entity.MemberBehaviorEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Types;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BehaviorEventService {

    private final BehaviorEventRepository eventRepository;
    private static final String INSERT_EVENT = """
            INSERT INTO member_behavior_event
                (event_id, member_id, event_type, occurred_at, keyword, variant_id)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE event_id = member_behavior_event.event_id
            """;

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void saveBehaviorEvent(List<MemberBehaviorEvent> events) {
        if (events.isEmpty()) {
            return;
        }

        // 일단은 DB 저장하는 부분을 대충 JPA로 저장하는 구조로 하고, 나중에 JDBC Update를 하는 구조로 한번 생각해보기
        eventRepository.saveAll(events);

//        jdbcTemplate.batchUpdate(INSERT_EVENT, events, events.size(), (statement, event) -> {
//            statement.setString(1, event.getEventId());
//            statement.setLong(2, event.getMemberId());
//            statement.setString(3, event.getEventType().name());
//            statement.setObject(4, event.getOccurredAt());
//            statement.setString(5, event.getKeyword());
//            statement.setObject(6, event.getVariantId(), Types.BIGINT);
//        });
    }
}
