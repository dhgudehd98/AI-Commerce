package com.sh.aicommerce.batch.memberClustering.service;

import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.cluster.repository.MemberClusterCentersRepository;
import com.sh.aicommerce.entity.MemberClusterCenters;
import org.springframework.batch.item.ExecutionContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record ClusterModelVersions(MemberClusterCentersRepository repository, String embeddingModel, int selectedK) {
    // 이전 배정 체크포인트 복원 및 최초 단일 모델 공개 전 조회에만 사용한다.
    private static final int PREVIOUS_ASSIGNMENT_K = 8;
    private static final String KEY_CHECKPOINT = "memberClustering.modelKey";
    private static final String CHECKPOINT = "memberClustering.modelVersion";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuuMMddHHmmssSSSSSSSSS");

    public static String version(LocalDateTime cutoff) {
        return "-v" + FORMAT.format(cutoff);
    }

    public String latestKey(LocalDateTime cutoff, int k) {
        String prefix = MemberClusterCenters.key(k, "");
        return repository.latestKey(k, prefix, prefix + version(cutoff));
    }

    public List<MemberClusterCenters> pin(LocalDateTime cutoff, ExecutionContext context) {
        String key;
        if (context.containsKey(KEY_CHECKPOINT)) {
            key = context.getString(KEY_CHECKPOINT);
        } else if (context.containsKey(CHECKPOINT)) {
            key = MemberClusterCenters.key(PREVIOUS_ASSIGNMENT_K, context.getString(CHECKPOINT));
        } else {
            key = repository.latestWeeklyKey(cutoff, embeddingModel);
            if (key == null) key = latestKey(cutoff, selectedK);
            if (key == null && selectedK != PREVIOUS_ASSIGNMENT_K) {
                key = latestKey(cutoff, PREVIOUS_ASSIGNMENT_K);
            }
        }
        if (key == null) {
            throw new MemberClusterException("공개된 모델이 없습니다. 학습을 먼저 실행하세요.");
        }
        var model = load(key);
        context.putString(KEY_CHECKPOINT, key);
        return List.of(model);
    }

    public MemberClusterCenters load(String key) {
        var models = repository.findByModelKeyInOrderByRequestedK(List.of(key));
        if (models.size() != 1 || !embeddingModel.equals(models.get(0).getEmbeddingModel())) {
            throw new MemberClusterException("군집 모델이 없거나 임베딩 버전이 일치하지 않습니다.");
        }
        return models.get(0);
    }
}
