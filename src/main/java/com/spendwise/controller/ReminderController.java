package com.spendwise.controller;

import com.spendwise.dto.ReminderRequest;
import com.spendwise.dto.ReminderResponse;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.User;
import com.spendwise.repository.UserRepository;
import com.spendwise.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<ReminderResponse>> getReminders(Authentication authentication) {
        UUID userId = resolveUserId(authentication);
        return ResponseEntity.ok(reminderService.getReminders(userId));
    }

    @PostMapping
    public ResponseEntity<ReminderResponse> createReminder(
            Authentication authentication,
            @Valid @RequestBody ReminderRequest request
    ) {
        UUID userId = resolveUserId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.createReminder(userId, request));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleReminder(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = resolveUserId(authentication);
        reminderService.toggleReminder(userId, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = resolveUserId(authentication);
        reminderService.deleteReminder(userId, id);
        return ResponseEntity.noContent().build();
    }

    private UUID resolveUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return user.getId();
    }
}
