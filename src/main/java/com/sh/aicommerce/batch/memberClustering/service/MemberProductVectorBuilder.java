package com.sh.aicommerce.batch.memberClustering.service;

import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterModel;
import com.sh.aicommerce.cluster.repository.MemberClusterAssignmentRepository.MemberProductSignalRow;
import com.sh.aicommerce.product.embedding.ProductEmbeddingRepository;
import java.time.Duration;
import java.time.LocalDateTime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record MemberProductVectorBuilder(ProductEmbeddingRepository embeddingRepository,
                                         String embeddingModel, double purchaseWeight,
                                         double wishWeight, double halfLifeDays) {

    public MemberProductVectorBuilder {
        for (double value : new double[]{purchaseWeight, wishWeight, halfLifeDays}) {
            if (!Double.isFinite(value) || value <= 0) {
                throw new MemberClusterException("행동 가중치와 반감기는 유한한 양수여야 합니다.");
            }
        }
    }

    public Map<Long, double[]> build(List<? extends MemberProductSignalRow> signals,
                                     LocalDateTime fromAt, LocalDateTime toAt) {
        List<Long> productIds = signals.stream().map(MemberProductSignalRow::getProductId).distinct().toList();

        Map<Long, double[]> embeddings = new HashMap<>();
        if (!productIds.isEmpty()) {
            embeddingRepository.findAllById(productIds).forEach(product -> {
                if (embeddingModel.equals(product.getModelName())) {
                    float[] raw = product.toVector();
                    double[] unit = new double[raw.length];
                    for (int i = 0; i < raw.length; i++) {
                        unit[i] = raw[i];
                    }
                    if (MemberClusterModel.normalize(unit)) {
                        embeddings.put(product.getProductId(), unit);
                    }
                }
            });
        }

        Map<Long, double[]> vectors = new HashMap<>();
        for (var signal : signals) {
            double[] embedding = embeddings.get(signal.getProductId());
            LocalDateTime at = signal.getOccurredAt();
            if (embedding == null || at == null || at.isBefore(fromAt) || !at.isBefore(toAt)) {
                continue;
            }

            double[] sum = vectors.computeIfAbsent(signal.getMemberId(), id -> new double[embedding.length]);
            if (sum.length != embedding.length) {
                throw new MemberClusterException("서로 다른 차원의 상품 임베딩이 섞여 있습니다.");
            }

            double ageDays = (double) Duration.between(at, toAt).toNanos() / Duration.ofDays(1).toNanos();
            double baseWeight = signal.getOrderItemId() == null ? wishWeight : purchaseWeight;
            double weight = baseWeight * Math.pow(0.5, ageDays / halfLifeDays);
            for (int i = 0; i < sum.length; i++) {
                sum[i] += embedding[i] * weight;
            }
        }

        vectors.values().removeIf(vector -> !MemberClusterModel.normalize(vector));
        return vectors;
    }
}
