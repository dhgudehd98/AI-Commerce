package com.sh.aicommerce.batch.popular.listener;

import com.sh.aicommerce.batch.listener.BatchStepLoggingListener;
import org.springframework.stereotype.Component;

@Component
public class PopularProductStepListener extends BatchStepLoggingListener {

    public PopularProductStepListener() {
        super("인기 상품 배치");
    }
}
