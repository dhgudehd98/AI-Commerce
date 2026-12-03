package com.sh.aicommerce.order.controller;


import com.sh.aicommerce.order.dto.OrderCancelRequestDto;
import com.sh.aicommerce.order.dto.OrderSheetResponseDto;
import com.sh.aicommerce.order.service.OrderService;
import com.sh.aicommerce.weather.dto.WeatherApiResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    @Value("${toss.payment.widget.sdk-client-key}")
    private String widgetSdkClientKey;

    @Value("${toss.payment.billing.sdk-client-key}")
    private String billingSdkClientKey;


    @GetMapping("/sheet/{variantId}")
    public ResponseEntity<?> orderSheet(
            @PathVariable Long variantId,
            @RequestParam Long optionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(orderService.orderSheet((Long) authentication.getPrincipal(), variantId, optionId));
    }

    @PostMapping("cancel/{orderId}")
    public ResponseEntity<?> cancel(
            @RequestBody OrderCancelRequestDto requestDto,
            @PathVariable Long orderId
    ) {
        Long memberId = 1L;
        return ResponseEntity.ok(orderService.cancel(memberId, orderId, requestDto));
    }

    @GetMapping("list")
    public ResponseEntity<?> orderList(
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(orderService.orderList(memberId));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<?> orderDetail(
            @PathVariable String orderNumber,
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.of(orderService.orderDetailInfo(memberId, orderNumber));
    }



}
