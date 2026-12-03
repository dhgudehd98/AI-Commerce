package com.sh.aicommerce.payment.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sh.aicommerce.payment.dto.request.CardBillingPaymentRequestDto;
import com.sh.aicommerce.payment.dto.request.PaymentRequestDto;
import com.sh.aicommerce.payment.service.PaymentPrepareService;
import com.sh.aicommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pay")
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/result/{orderNumber}")
    public ResponseEntity<?> getPaymentResult(@PathVariable String orderNumber, Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return paymentService.findCustomerPaymentResult(orderNumber, memberId)
                .map(result -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).cacheControl(CacheControl.noStore()).build());
    }

    @PostMapping("{variantId}")
    public ResponseEntity<?> prepare(
            @RequestBody PaymentRequestDto paymentRequestDto,
            @PathVariable(name = "variantId") Long variantId,
            @RequestParam("optionId") Long optionId,
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "로그인이 필요합니다."));
        }
        log.info("[PAYMENT] stage=PREPARE event=RECEIVED orderNumber={} memberId={} variantId={} optionId={} method={}",
                paymentRequestDto.getOrderNumber(), memberId, variantId, optionId, paymentRequestDto.getPaymentMethod());
        return ResponseEntity.ok(paymentService.getPaymentLockByOrderNumber(memberId, variantId, optionId, paymentRequestDto));
//        return ResponseEntity.ok(paymentService.preparePay(memberId, variantId, optionId, paymentRequestDto));
    }

//    @PostMapping("cardBilling")
//    public ResponseEntity<?> payByCardBilling(
////            Authentication authentication
//            @RequestBody String orderNumber
//    ) throws JsonProcessingException {
//        Long memberId = 1L;
//        return ResponseEntity.ok(paymentService.payByTossBillingCard(memberId, orderNumber));
//    }


    @PostMapping("cardBilling")
    public ResponseEntity<?> payCard(
            @Valid @RequestBody CardBillingPaymentRequestDto request,
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "로그인이 필요합니다."));
        }
        return ResponseEntity.ok(paymentService.adjustPaymentResult(memberId, request));
    }
}
