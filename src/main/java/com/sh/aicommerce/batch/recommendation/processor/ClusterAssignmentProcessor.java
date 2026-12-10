//package com.sh.aicommerce.batch.recommendation.processor;
//
//import com.sh.aicommerce.batch.recommendation.dto.MemberBehaviorVector;
//import com.sh.aicommerce.entity.MemberClusterAssignment;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.batch.item.ItemProcessor;
//
//@Slf4j
//public class ClusterAssignmentProcessor implements ItemProcessor<MemberBehaviorVector, MemberClusterAssignment> {
//
//    private Long batchId;
//
//    public ClusterAssignmentProcessor(Long batchId) {
//        this.batchId = batchId;
//    }
//
//    @Override
//    public MemberClusterAssignment process(MemberBehaviorVector behaviorVector) throws Exception {
//
//    }
//}