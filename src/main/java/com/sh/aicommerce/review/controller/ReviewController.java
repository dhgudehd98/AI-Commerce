package com.sh.aicommerce.review.controller;

import com.sh.aicommerce.review.dto.ReviewRequestDto;
import com.sh.aicommerce.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review")
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("{orderItemId}")
    public ResponseEntity<?> createReview(
            @PathVariable("orderItemId") Long orderItemId,
            @RequestBody ReviewRequestDto request,
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long memberId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reviewService.createReview(memberId, orderItemId, request));
    }

    @PostMapping("update/{orderItemId}")
    public ResponseEntity<?> updateReview(
            @PathVariable("orderItemId") Long orderItemId,
            @RequestBody ReviewRequestDto request
    ) {
        Long memberId = 1L;
        return ResponseEntity.ok(reviewService.updateReview(memberId, orderItemId, request));
    }

    @DeleteMapping("delete/{orderItemId}")
    public ResponseEntity<?> deleteReview(
            @PathVariable("orderItemId") Long orderItemId
    ) {
        Long memberId = 1L;
        return ResponseEntity.ok(reviewService.deleteReview(memberId, orderItemId));
    }

    @PostMapping("reWrite/{orderItemId}")
    public ResponseEntity<?> reWriteReview(
            @PathVariable("orderItemId") Long orderItemId,
            @RequestBody ReviewRequestDto request
    ) {
        Long memberId = 1L;
        return ResponseEntity.ok(reviewService.reWriteReview(memberId, orderItemId, request));
    }
}