package com.sh.aicommerce.order.dto;

import com.sh.aicommerce.entity.Delivery;
import com.sh.aicommerce.entity.Orders;
import com.sh.aicommerce.entity.Payment;
import com.sh.aicommerce.enums.delivery.DeliveryCompany;
import com.sh.aicommerce.enums.delivery.DeliveryStatus;
import com.sh.aicommerce.enums.order.OrderStatus;
import com.sh.aicommerce.enums.payment.CardCompany;
import com.sh.aicommerce.enums.payment.PaymentMethod;
import com.sh.aicommerce.enums.payment.PaymentStatus;
import com.sh.aicommerce.wms.outbound.enums.OutboundStatus;

import java.time.LocalDateTime;

public record OrderDetailResponseDto(
        Long orderId, String orderNumber, String orderStatus, LocalDateTime orderedAt,
        ProductInfo product, OutboundStatus outboundStatus,
        DeliveryInfo delivery, PaymentInfo payment, boolean reviewWriteAvailable
) {
    public OrderDetailResponseDto(
            Orders order, Long orderItemId, Long variantId, Long optionId, String productName, String brandName,
            String size, String imageUrl, Integer quantity, Integer productAmount,
            OutboundStatus outboundStatus, Delivery delivery, Payment payment, Long existingReviewId
    ) {
        this(order.getId(), order.getOrderNumber(), order.getStatus().getStatus(), order.getOrderedAt(),
                new ProductInfo(orderItemId, variantId, optionId, productName, brandName, size, imageUrl, quantity, productAmount),
                outboundStatus, DeliveryInfo.from(delivery), PaymentInfo.from(payment),
                orderItemId != null && existingReviewId == null && order.getStatus() == OrderStatus.DELIVERED
                        && delivery != null && delivery.getDeliveryStatus() == DeliveryStatus.DELIVERED);
    }

    public record ProductInfo(
            Long orderItemId, Long variantId, Long optionId, String productName, String brandName,
            String size, String imageUrl, Integer quantity, Integer productAmount
    ) {
    }

    public record DeliveryInfo(
            DeliveryStatus status, String recipientName, String recipientPhone, String zipCode,
            String address, String addressDetail, ReceiverMethod receiverMethod, String deliveryRequestMessage,
            DeliveryCompany company, String trackingNumber, LocalDateTime shippedAt, LocalDateTime deliveredAt
    ) {
        private static DeliveryInfo from(Delivery delivery) {
            if (delivery == null) {
                return null;
            }
            return new DeliveryInfo(delivery.getDeliveryStatus(), delivery.getRecipientName(),
                    delivery.getRecipientPhone(), delivery.getZipCode(), delivery.getAddress(),
                    delivery.getAddressDetail(), delivery.getReceiverMethod(), delivery.getDeliveryRequestMessage(),
                    delivery.getDeliveryCompany(), delivery.getTrackingNumber(), delivery.getShippedAt(),
                    delivery.getDeliveredAt());
        }
    }

    public record PaymentInfo(
            String paymentKey, PaymentStatus status, PaymentMethod method, String methodLabel,
            CardCompany cardCompany, Integer installmentMonths, Integer amount, LocalDateTime paidAt
    ) {
        private static PaymentInfo from(Payment payment) {
            if (payment == null) {
                return null;
            }
            return new PaymentInfo(payment.getPaymentKey(), payment.getStatus(), payment.getPaymentMethod(),
                    payment.getPaymentMethodLabel(), payment.getCardCompany(), payment.getInstallmentMonths(),
                    payment.getAmount(), payment.getPaidAt());
        }
    }
}
