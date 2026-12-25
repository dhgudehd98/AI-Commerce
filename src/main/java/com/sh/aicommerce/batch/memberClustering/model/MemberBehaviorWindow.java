package com.sh.aicommerce.batch.memberClustering.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** 평가와 학습에 사용하는 KST 기준 직전 7일. 결제 시각의 양 끝은 조회 쿼리에서 제외한다. */
public record MemberBehaviorWindow(LocalDateTime to) {
    public static MemberBehaviorWindow fromStartedAt(String startedAt) {
        if (startedAt == null || startedAt.isBlank()) {
            throw new MemberClusterException("회원 행동 조회 기준 시각 startedAt이 필요합니다.");
        }
        try {
            return new MemberBehaviorWindow(LocalDateTime.parse(startedAt));
        } catch (DateTimeParseException ex) {
            throw new MemberClusterException("startedAt은 ISO 형식의 KST 기준 일시여야 합니다.");
        }
    }

    public LocalDateTime from() {
        return to.minusWeeks(1);
    }
}
