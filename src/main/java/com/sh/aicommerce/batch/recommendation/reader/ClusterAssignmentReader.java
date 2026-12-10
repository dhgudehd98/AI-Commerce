//package com.sh.aicommerce.batch.recommendation.reader;
//
//import com.sh.aicommerce.batch.recommendation.dto.MemberBehaviorVector;
//import com.sh.aicommerce.cluster.repository.MemberClusterAssignmentRepository;
//import com.sh.aicommerce.memberInterest.repository.MemberInterestRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.batch.item.*;
//
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Slf4j
//public class ClusterAssignmentReader implements ItemStreamReader<MemberBehaviorVector> {
//
//    private final LocalDateTime fromAt;
//    private final LocalDateTime toAt;
//    private final int pageSize;
//
//    private final Long PURCHASE_SCORE = 5L;
//    private final Long VIEW_SCORE = 3L;
//
//    private final MemberClusterAssignmentRepository clusterRepository;
//    private final MemberInterestRepository memberInterestRepository;
//
//    private final String CHECK_POINT_KEY = "memberInterest.lastMemberId";
//    private Iterator<MemberBehaviorVector> currentPage = Collections.emptyIterator();
//    private Long lastMemberId;
//
//    public ClusterAssignmentReader(LocalDateTime fromAt, LocalDateTime toAt, int pageSize, MemberClusterAssignmentRepository clusterRepository, MemberInterestRepository memberInterestRepository) {
//        this.fromAt = fromAt;
//        this.toAt = toAt;
//        this.pageSize = pageSize;
//        this.clusterRepository = clusterRepository;
//        this.memberInterestRepository = memberInterestRepository;
//    }
//
//    @Override
//    public void open(ExecutionContext executionContext) throws ItemStreamException {
//        lastMemberId = executionContext.getLong(CHECK_POINT_KEY, 0L);
//        currentPage = Collections.emptyIterator();
//        log.info("[회원 정보 구매내역 / 상품 이벤트 기반 클러스터링 시작 ] fromAt={} toAt={} pageSize={} startAfterMemberId={}",
//                fromAt, toAt, pageSize, lastMemberId);
//    }
//    @Override
//    public MemberBehaviorVector read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
//        if (!currentPage.hasNext()) {
//            currentPage = nextPage().iterator();
//        }
//
//        if(!currentPage.hasNext())
//            return null;
//
//        MemberBehaviorVector cluster = currentPage.next();
//        lastMemberId = cluster.memberId();
//
//        return cluster;
//    }
//
//    private List<MemberBehaviorVector> nextPage() {
//        List<Long> memberIds = memberInterestRepository.findActiveMemberInPurchaseAndBehaviorEvent(fromAt, toAt, pageSize, lastMemberId);
//
//        Map<Long, Map<Long, Long>> vector = new HashMap<>();
//        for(var row : clusterRepository.findMemberProductBehaviors(fromAt, toAt, memberIds)){
//
//            // 점수 계산
//            long score = row.getPurchaseCount() * PURCHASE_SCORE
//                    + row.getViewCount() * VIEW_SCORE;
//
//            vector.computeIfAbsent(row.getMemberId(), id -> new HashMap<>())
//                    .put(row.getProductId(), score);
//
//        }
//
//        return memberIds.stream()
//                .map(memberId -> new MemberBehaviorVector(
//                        memberId,
//                        vector.getOrDefault(memberId, Map.of())
//                ))
//                .collect(Collectors.toList());
//
//
//    }
//
//
//
//    @Override
//    public void update(ExecutionContext executionContext) throws ItemStreamException {
//        executionContext.putLong(CHECK_POINT_KEY, lastMemberId);
//    }
//}