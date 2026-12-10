package com.sh.aicommerce.batch.recommendation.listener;

import com.sh.aicommerce.batch.listener.BatchStepLoggingListener;
import org.springframework.stereotype.Component;

@Component
public class RecommendationStepListener extends BatchStepLoggingListener {

    public RecommendationStepListener() {
        super("추천 배치");
    }
}
