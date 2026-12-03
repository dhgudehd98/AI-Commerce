package com.sh.aicommerce.order.dto;

import com.sh.aicommerce.enums.delivery.DeliveryStatus;
import com.sh.aicommerce.enums.order.OrderStatus;
import com.sh.aicommerce.enums.payment.PaymentStatus;

import java.time.LocalDateTime;

public record OrderListResponseRecord(
        Long orderId,
        String paymentKey,
        String orderNumber,
        Long variantId,
        Long optionId,
        String productName,
        String imageUrl,
        String size,
        String orderStatus,
        PaymentStatus paymentStatus,
        DeliveryStatus deliveryStatus,
        LocalDateTime orderedAt,
        boolean cancelRequestAvailable
) {
    public OrderListResponseRecord(
            Long orderId, String paymentKey, String orderNumber, Long variantId, Long optionId,
            String productName, String imageUrl, String size, OrderStatus orderStatus,
            PaymentStatus paymentStatus, DeliveryStatus deliveryStatus,
            LocalDateTime orderedAt, boolean cancelRequestAvailable
    ) {
        this(orderId, paymentKey, orderNumber, variantId, optionId, productName, imageUrl, size,
                orderStatus.getStatus(), paymentStatus, deliveryStatus, orderedAt, cancelRequestAvailable);
    }
}
