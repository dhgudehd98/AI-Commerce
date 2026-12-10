package com.sh.aicommerce.batch.popular.writer;

import com.sh.aicommerce.entity.PopularProduct;
import com.sh.aicommerce.popularProduct.repository.PopularProductRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

public class PopularWriter implements ItemWriter<PopularProduct> {

    private final PopularProductRepository popularProductRepository;

    public PopularWriter(PopularProductRepository popularProductRepository) {
        this.popularProductRepository = popularProductRepository;
    }

    @Override
    public void write(Chunk<? extends PopularProduct> chunk) throws Exception {
        popularProductRepository.saveAll(chunk.getItems());
    }
}