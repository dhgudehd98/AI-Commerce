package com.sh.aicommerce.batch.recommendation.writer;

import com.sh.aicommerce.batch.recommendation.dto.MemberInterestInput;
import com.sh.aicommerce.batch.recommendation.reader.MemberInterestReader;
import com.sh.aicommerce.entity.MemberInterest;
import com.sh.aicommerce.memberInterest.repository.MemberInterestRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.util.List;

public class MemberInterestWriter implements ItemWriter<MemberInterest> {

    private final MemberInterestRepository interestRepository;

    public MemberInterestWriter(MemberInterestRepository interestRepository) {
        this.interestRepository = interestRepository;
    }

    @Override
    public void write(Chunk<? extends MemberInterest> chunk) throws Exception {
        interestRepository.saveAll(chunk.getItems());
    }
}