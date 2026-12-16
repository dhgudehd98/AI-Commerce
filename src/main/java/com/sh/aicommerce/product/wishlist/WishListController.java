package com.sh.aicommerce.product.wishlist;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class WishListController {

    private final WishListService service;

    @GetMapping("/api/product/{productId}/wishlist")
    public WishListStatus status(@PathVariable Long productId, Authentication authentication) {
        Long memberId = authentication != null && authentication.getPrincipal() instanceof Long id ? id : null;
        return service.status(memberId, productId);
    }

    @PutMapping("/api/product/{productId}/wishlist")
    public WishListStatus add(@PathVariable Long productId, @AuthenticationPrincipal Long memberId) {
        return service.add(memberId, productId);
    }

    @DeleteMapping("/api/product/{productId}/wishlist")
    public WishListStatus remove(@PathVariable Long productId, @AuthenticationPrincipal Long memberId) {
        return service.remove(memberId, productId);
    }

    @GetMapping("/api/members/me/wishlist")
    public Page<WishListItem> list(@AuthenticationPrincipal Long memberId, Pageable pageable) {
        return service.list(memberId, pageable);
    }
}
