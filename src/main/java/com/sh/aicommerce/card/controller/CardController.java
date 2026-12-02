package com.sh.aicommerce.card.controller;

import com.sh.aicommerce.card.dto.SavedCardResultDto;
import com.sh.aicommerce.card.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/card")
public class CardController {

    private final CardService cardService;

    @GetMapping("")
    public ResponseEntity<?> getCardInPayment(
            Authentication authentication
    ) {
        return ResponseEntity.ok(new SavedCardResultDto(cardService.getCardInPayment((Long)authentication.getPrincipal())));
    }

    @GetMapping("/list")
    public ResponseEntity<?> getCardListInPayment(
            Authentication authentication
    ) {
        return ResponseEntity.ok(cardService.getCardListInPayment((Long)authentication.getPrincipal()));
    }
}