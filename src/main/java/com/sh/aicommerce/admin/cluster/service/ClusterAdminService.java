package com.sh.aicommerce.admin.cluster.service;

import com.sh.aicommerce.admin.cluster.dto.ClusterAdminDto.*;
import com.sh.aicommerce.auth.repository.AuthRepository;
import com.sh.aicommerce.cluster.repository.*;
import com.sh.aicommerce.entity.MemberClusterConfig;
import com.sh.aicommerce.entity.MemberClusterEvaluation.Status;
import com.sh.aicommerce.enums.member.MemberType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClusterAdminService {
    private static final int PAGE_SIZE = 20;
    private static final int MAX_REASON = 500;
    private static final int MIN_TRAINING_K = 2;
    private final AuthRepository members;
    private final MemberClusterEvaluationRepository evaluations;
    private final MemberClusterEvaluationResultRepository results;
    private final MemberClusterEvaluationClusterRepository clusters;
    private final MemberClusterConfigRepository configs;

    public static class RequestFailure extends RuntimeException {
        public final HttpStatus status;

        public RequestFailure(HttpStatus status, String message) {
            super(message);
            this.status = status;
        }
    }

    private void authorize(Long admin) {
        if (admin == null) {
            throw new RequestFailure(HttpStatus.FORBIDDEN, "관리자 권한이 필요합니다.");
        }
    }

    private Pageable latest(int page) {
        if (page < 0) throw new RequestFailure(HttpStatus.BAD_REQUEST, "페이지 번호를 확인하세요.");
        return PageRequest.of(page, PAGE_SIZE, Sort.by("id").descending());
    }

    public Page<Run> runs(Long admin, int page) {
        authorize(admin);
        return evaluations.findAll(latest(page)).map(Run::of);
    }

    public Page<Config> history(Long admin, int page) {
        authorize(admin);
        return configs.findAll(latest(page)).map(Config::of);
    }

    public Detail detail(Long admin, long id) {
        authorize(admin);
        var run = evaluations.findById(id).orElseThrow(() ->
                new RequestFailure(HttpStatus.NOT_FOUND, "평가 이력이 없습니다."));
        var scores = results.findByEvaluationIdOrderByClusterCount(id).stream().map(Score::of).toList();
        var groups = clusters.findByEvaluationResultEvaluationIdOrderByClusterId(id).stream()
                .collect(Collectors.groupingBy(c -> c.getEvaluationResult().getClusterCount(),
                        Collectors.mapping(Cluster::of, Collectors.toList())));
        return new Detail(Run.of(run), scores, groups);
    }

    @Transactional
    public Config select(Long admin, long id, Selection selection) {
        authorize(admin);
        String reason = selection.reason() == null ? "" : selection.reason().strip();
        if (reason.isBlank() || reason.length() > MAX_REASON || selection.k() < MIN_TRAINING_K) {
            throw new RequestFailure(HttpStatus.BAD_REQUEST, "K는 2 이상이고 선택 사유는 1~500자여야 합니다.");
        }
        var result = results.findByEvaluationIdAndClusterCount(id, selection.k()).orElseThrow(() ->
                new RequestFailure(HttpStatus.BAD_REQUEST, "해당 평가에서 산출된 K를 선택하세요."));
        if (result.getEvaluation().getStatus() != Status.COMPLETED || result.getSuccessfulRuns() < 1
                || result.getMinMembers() < 1) {
            throw new RequestFailure(HttpStatus.CONFLICT, "완료된 평가의 유효한 결과만 선택할 수 있습니다.");
        }
        return Config.of(configs.save(new MemberClusterConfig(result, admin, reason)));
    }
}
