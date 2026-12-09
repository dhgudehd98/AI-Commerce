package com.sh.aicommerce.batch.recommendation.reader;

import com.sh.aicommerce.batch.recommendation.dto.BehaviorRecord;
import com.sh.aicommerce.batch.recommendation.dto.MemberInterestInput;
import com.sh.aicommerce.batch.recommendation.dto.PurchaseRecord;
import com.sh.aicommerce.memberInterest.repository.MemberInterestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
public class MemberInterestReader implements ItemStreamReader<MemberInterestInput> {

    private final MemberInterestRepository interestRepository;
    private final LocalDateTime fromAt;
    private final LocalDateTime toAt;
    private final int pageSize;

    public MemberInterestReader(MemberInterestRepository interestRepository, LocalDateTime fromAt, LocalDateTime toAt, int pageSize) {
        this.interestRepository = interestRepository;
        this.fromAt = fromAt;
        this.toAt = toAt;
        this.pageSize = pageSize;
    }

    private final String CHECK_POINT_KEY = "memberInterest.lastMemberId";
    private Iterator<MemberInterestInput> currentPage = Collections.emptyIterator();
    private Long lastMemberId;

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        lastMemberId = executionContext.getLong(CHECK_POINT_KEY, 0L);
        currentPage = Collections.emptyIterator();
        log.info("[회원 관심사 Reader 시작] fromAt={} toAt={} pageSize={} startAfterMemberId={}",
                fromAt, toAt, pageSize, lastMemberId);
    }

    @Override
    public MemberInterestInput read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {

        if(!currentPage.hasNext())
            currentPage = nextPage().iterator();

        if (!currentPage.hasNext()) {
            return null;
        }

        MemberInterestInput input = currentPage.next();
        lastMemberId = input.memberId();

        return input;
    }

    private List<MemberInterestInput> nextPage() {
        // 최근 활동이 있는 사용잗르 조사(구매내역, 검색이나 상품에 대한 정보를 바탕으로)
        List<Long> memberIds = interestRepository.findActiveMemberInPurchaseAndBehaviorEvent(fromAt, toAt, pageSize, lastMemberId);

        if (memberIds.isEmpty()) {
            log.debug("[회원 관심사 Reader 조회 완료] lastMemberId={}", lastMemberId);
            return List.of();
        }

        // 최근 구매 내역을 바탕으로 category, brandId에 대한 값 추출
        Map<Long, List<PurchaseRecord>> purchaseRecords =
                interestRepository.findPurchaseRecordInMemberId(fromAt, toAt, memberIds)
                .stream()
                .collect(Collectors.groupingBy(PurchaseRecord::memberId));

        // 최근 이벤트를 바탕으로 category, brandId에 대한 값 추출
        Map<Long, List<BehaviorRecord>> eventRecords =
                interestRepository.findEventRecordMemberId(fromAt, toAt, memberIds)
                        .stream()
                        .collect(Collectors.groupingBy(BehaviorRecord::memberId));

        if (log.isDebugEnabled()) {
            log.debug("[회원 관심사 페이지 조회] members={} purchases={} events={} afterMemberId={}",
                    memberIds.size(),
                    purchaseRecords.values().stream().mapToInt(List::size).sum(),
                    eventRecords.values().stream().mapToInt(List::size).sum(),
                    lastMemberId);
        }

        return memberIds.stream()
                .map(memberId -> new MemberInterestInput(
                        memberId,
                        purchaseRecords.getOrDefault(memberId, List.of()),
                        eventRecords.getOrDefault(memberId, List.of())
                ))
                .toList();
    }

    // 커밋 단위를 바탕으로 Check Point 설정
    // 재시도 시, 해당 memberId에 대한 값 부터 처리하기 위해서
    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        executionContext.putLong(CHECK_POINT_KEY, lastMemberId);
    }
}