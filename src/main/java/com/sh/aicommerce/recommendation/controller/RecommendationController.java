package com.sh.aicommerce.recommendation.controller;

import com.sh.aicommerce.recommendation.service.RecommendationService;
import com.sh.aicommerce.recommendation.dto.RecommendationProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommend")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    public List<RecommendationProductDto> getRecommendProduct(
            Authentication authentication
    ){
        Long memberId = authentication == null ? null : (Long) authentication.getPrincipal();
        return recommendationService.getRecommendProductCandidates(memberId);
    }
}
