package com.sh.aicommerce.batch.popular.tasklet;

import com.sh.aicommerce.batch.popular.exception.PopularProductException;
import com.sh.aicommerce.entity.PopularProduct;
import com.sh.aicommerce.popularProduct.repository.PopularProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
public class GeneratePopularProductTasklet implements Tasklet {

    private final LocalDateTime from;
    private final LocalDateTime to;
    private final PopularProductRepository popularProductRepository;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        long batchId = contribution.getStepExecution().getJobExecution().getJobInstance().getId();
        var candidates = popularProductRepository.findPopularProductLimit10(from, to);

        if (candidates.isEmpty()) {
            throw new PopularProductException("인기 상품 집계 결과 없음 batchId=" + batchId
                    + " from=" + from + " to=" + to);
        }

        var products = candidates.stream()
                .map(item -> PopularProduct.create(batchId, item.productId(), item.category(),
                        item.brandId(), item.purchaseCount(), to))
                .toList();
        popularProductRepository.saveAll(products);
        log.info("[인기 상품 집계] batchId={} from={} to={} count={}", batchId, from, to, products.size());
        return RepeatStatus.FINISHED;
    }
}
