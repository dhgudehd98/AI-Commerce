package com.sh.aicommerce.product.wishlist;

import java.time.LocalDateTime;

public record WishListItem(Long productId, LocalDateTime createdAt) {
}
