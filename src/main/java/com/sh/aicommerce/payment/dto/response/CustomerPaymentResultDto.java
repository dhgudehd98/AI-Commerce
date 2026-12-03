package com.sh.aicommerce.payment.dto.response;

import com.sh.aicommerce.entity.OrderItem;
import com.sh.aicommerce.entity.ProductImage;
import com.sh.aicommerce.enums.payment.PaymentMethod;
import com.sh.aicommerce.enums.payment.PaymentStatus;
import com.sh.aicommerce.enums.product.ProductImageType;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record CustomerPaymentResultDto(
        String orderNumber,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        Integer amount,
        LocalDateTime paidAt,
        List<Item> items
) {
    public record Item(
            Long orderItemId,
            String productName,
            String brandName,
            String size,
            Integer quantity,
            Integer totalPrice,
            String imageUrl
    ) {
        public static Item from(OrderItem item) {
            var option = item.getProductOption();
            String thumbnail = option.getProductVariant().getImages().stream()
                    .filter(image -> image.getImageType() == ProductImageType.THUMBNAIL)
                    .min(Comparator.comparing(ProductImage::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)))
                    .map(ProductImage::getImageUrl)
                    .orElse(null);

            return new Item(item.getId(), item.getProductNameSnapshot(), item.getBrandNameSnapshot(),
                    option.getSize(), item.getQuantity(), item.getLineTotalPrice(), thumbnail);
        }
    }
}
