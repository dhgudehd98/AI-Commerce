package com.sh.aicommerce.product.wishlist;

import com.sh.aicommerce.common.exception.product.ProductException;
import com.sh.aicommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class WishListService {

    private static final ZoneId WISH_TIME_ZONE = ZoneId.of("Asia/Seoul");

    private final WishListRepository repository;
    private final ProductRepository productRepository;

    @Transactional
    public WishListStatus add(Long memberId, Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductException("상품이 존재하지 않습니다.");
        }
        repository.addIfAbsent(memberId, productId, LocalDateTime.now(WISH_TIME_ZONE));
        return new WishListStatus(true, repository.countByProduct_Id(productId));
    }

    @Transactional
    public WishListStatus remove(Long memberId, Long productId) {
        repository.remove(memberId, productId);
        return new WishListStatus(false, repository.countByProduct_Id(productId));
    }

    @Transactional(readOnly = true)
    public WishListStatus status(Long memberId, Long productId) {
        return new WishListStatus(memberId != null && repository.existsByMember_IdAndProduct_Id(memberId, productId),
                repository.countByProduct_Id(productId));
    }

    @Transactional(readOnly = true)
    public Page<WishListItem> list(Long memberId, Pageable pageable) {
        return repository.findItems(memberId, pageable);
    }
}
