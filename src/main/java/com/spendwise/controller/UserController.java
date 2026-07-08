package com.spendwise.controller;

import com.spendwise.dto.UpdateCurrencyRequest;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.User;
import com.spendwise.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @PutMapping("/currency")
    public ResponseEntity<Void> updateCurrency(
            Authentication authentication,
            @Valid @RequestBody UpdateCurrencyRequest request
    ) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        user.setCurrency(request.currency().toUpperCase());
        userRepository.save(user);

        return ResponseEntity.noContent().build();
    }
}
