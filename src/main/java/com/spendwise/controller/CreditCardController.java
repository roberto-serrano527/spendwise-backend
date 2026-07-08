package com.spendwise.controller;

import com.spendwise.dto.CreditCardRequest;
import com.spendwise.dto.CreditCardResponse;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.User;
import com.spendwise.repository.UserRepository;
import com.spendwise.service.CreditCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/credit-cards")
@RequiredArgsConstructor
public class CreditCardController {

    private final CreditCardService creditCardService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<CreditCardResponse>> getCards(Authentication authentication) {
        UUID userId = resolveUserId(authentication);
        return ResponseEntity.ok(creditCardService.getCards(userId));
    }

    @PostMapping
    public ResponseEntity<CreditCardResponse> createCard(
            Authentication authentication,
            @Valid @RequestBody CreditCardRequest request
    ) {
        UUID userId = resolveUserId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(creditCardService.createCard(userId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = resolveUserId(authentication);
        creditCardService.deleteCard(userId, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CreditCardResponse> updateCard(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody CreditCardRequest request
    ) {
        UUID userId = resolveUserId(authentication);
        return ResponseEntity.ok(creditCardService.updateCard(userId, id, request));
    }

    private UUID resolveUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return user.getId();
    }
}
