package com.sh.aicommerce.batch.memberClustering.dto;

public interface ClusterCandidateProduct {

    Integer getClusterId();
    Long getProductId();

    Long getBuyerCount();

    Long getMemberCount();

    Integer getRanking();
}
