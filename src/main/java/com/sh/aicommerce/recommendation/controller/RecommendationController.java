package com.sh.aicommerce.recommendation.controller;

import com.sh.aicommerce.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommend")
public class RecommendationController {

    private final RecommendationService recommendationService;
    @GetMapping("")
    public ResponseEntity<?> getRecommendProduct() {

        Long memberId = 14L;
        return ResponseEntity.ok(recommendationService.getRecommendProductCandidates(memberId));
    }
}