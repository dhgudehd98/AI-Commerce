package com.sh.aicommerce.common.exception;


import com.sh.aicommerce.common.exception.auth.AuthException;
import com.sh.aicommerce.common.exception.brand.BrandException;
import com.sh.aicommerce.common.exception.card.CardException;
import com.sh.aicommerce.common.exception.delivery.DeliveryException;
import com.sh.aicommerce.common.exception.member.MemberException;
import com.sh.aicommerce.common.exception.order.OrderException;
import com.sh.aicommerce.common.exception.orderCancellation.OrderCancellationException;
import com.sh.aicommerce.common.exception.orderItem.OrderItemException;
import com.sh.aicommerce.common.exception.outbox.OutboxException;
import com.sh.aicommerce.common.exception.payment.PaymentException;
import com.sh.aicommerce.common.exception.payment.PaymentResultUnknownException;
import com.sh.aicommerce.common.exception.paymentAttempt.PaymentAttemptException;
import com.sh.aicommerce.common.exception.paymentCompensation.PaymentCompensationException;
import com.sh.aicommerce.common.exception.paymentLedger.PaymentLedgerException;
import com.sh.aicommerce.common.exception.recommendation.BehaviorEventException;
import com.sh.aicommerce.common.exception.recovery.PaymentCancellationRecoveryException;
import com.sh.aicommerce.common.exception.recovery.PaymentCancellationRecoveryHistoryException;
import com.sh.aicommerce.common.exception.recovery.PaymentRecoveryException;
import com.sh.aicommerce.common.exception.product.ProductException;
import com.sh.aicommerce.common.exception.productInventory.ProductInventoryException;
import com.sh.aicommerce.common.exception.refund.RefundException;
import com.sh.aicommerce.common.exception.review.ReviewException;
import com.sh.aicommerce.common.exception.search.SearchException;
import com.sh.aicommerce.common.exception.search.WeatherException;
import com.sh.aicommerce.common.exception.toss.TossPaymentException;
import com.sh.aicommerce.common.exception.toss.TossRestClientException;
import com.sh.aicommerce.common.exception.wms.InventoryException;
import com.sh.aicommerce.common.exception.wms.OutboundException;
import com.sh.aicommerce.common.exception.wms.OutboundNotFoundException;
import com.sh.aicommerce.common.exception.wms.WarehouseException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.security.auth.login.AccountException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BehaviorEventException.class)
    public ResponseEntity<?> handleBehaviorEventException(BehaviorEventException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(PaymentLedgerException.class)
    public ResponseEntity<?> handlePaymentLedgerException(PaymentLedgerException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(PaymentCompensationException.class)
    public ResponseEntity<?> handlePaymentCompensationException(PaymentCompensationException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(PaymentCancellationRecoveryHistoryException.class)
    public ResponseEntity<?> handlePaymentCancellationRecoveryHistoryException(PaymentCancellationRecoveryHistoryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(PaymentCancellationRecoveryException.class)
    public ResponseEntity<?> handlePaymentCancellationRecoveryException(PaymentCancellationRecoveryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(PaymentRecoveryException.class)
    public ResponseEntity<?> handlePaymentRecoveryException(PaymentRecoveryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(PaymentResultUnknownException.class)
    public ResponseEntity<?> handlePaymentResultUnknownException(PaymentResultUnknownException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", PaymentResultUnknownException.USER_MESSAGE));
    }

    @ExceptionHandler(ProductInventoryException.class)
    public ResponseEntity<?> handleProductInventoryException(ProductInventoryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(PaymentAttemptException.class)
    public ResponseEntity<?> handlePaymentAttemptException(PaymentAttemptException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(TossPaymentException.class)
    public ResponseEntity<?> handleTossPaymentException(TossPaymentException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(RefundException.class)
    public ResponseEntity<?> handleRefundException(RefundException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(TossRestClientException.class)
    public ResponseEntity<?> handleTossRestClientException(TossRestClientException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(OrderCancellationException.class)
    public ResponseEntity<?> handleOrderCancellationException(OrderCancellationException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(OutboundNotFoundException.class)
    public ResponseEntity<?> handleOutboundNotFoundException(OutboundNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(OutboundException.class)
    public ResponseEntity<?> handleOutboundException(OutboundException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(OutboxException.class)
    public ResponseEntity<?> handleOutboxException(OutboxException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(ReviewException.class)
    public ResponseEntity<?> handleReviewException(ReviewException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(OrderItemException.class)
    public ResponseEntity<?> handleOrderItemException(OrderItemException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(DeliveryException.class)
    public ResponseEntity<?> handleDeliveryException(DeliveryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(OrderException.class)
    public ResponseEntity<?> handleOrderException(OrderException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<?> handlePaymentException(PaymentException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(AccountException.class)
    public ResponseEntity<?> handleAccountException(AccountException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(CardException.class)
    public ResponseEntity<?> handleCardException(CardException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(WeatherException.class)
    public ResponseEntity<?> handleWeatherException(WeatherException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(SearchException.class)
    public ResponseEntity<?> handleSearchException(SearchException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(InventoryException.class)
    public ResponseEntity<?> handleInventoryException(InventoryException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(WarehouseException.class)
    public ResponseEntity<?> handleWarehouseException(WarehouseException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(ProductException.class)
    public ResponseEntity<?> handleProductException(ProductException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(BrandException.class)
    public ResponseEntity<?> handleBrandException(BrandException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }
    @ExceptionHandler(com.sh.aicommerce.common.exception.auth.AuthException.class)
    public ResponseEntity<?> handleAuthException(AuthException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("result", "N", "message", e.getMessage()));
    }

    @ExceptionHandler(MemberException.class)
    public ResponseEntity<Map<String, String>> handleMember(MemberException e) {
        Map<String, String> res = new HashMap<>();
        res.put("result", "N");
        res.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception e) {

        log.error("[Exception Error Message] : " + e.getMessage());
        Map<String, String> response = new HashMap<>();
        response.put("result", "N");
        response.put("message", "시스템 오류가 발생했습니다. 관리자에게 문의해주세요.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

}
