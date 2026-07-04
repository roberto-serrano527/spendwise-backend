package com.spendwise.service;

import com.spendwise.dto.ReminderRequest;
import com.spendwise.dto.ReminderResponse;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.Recurrence;
import com.spendwise.model.Reminder;
import com.spendwise.model.User;
import com.spendwise.repository.ReminderRepository;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ReminderResponse> getReminders(UUID userId) {
        return reminderRepository.findByUserIdAndIsActiveTrue(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReminderResponse createReminder(UUID userId, ReminderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Reminder reminder = Reminder.builder()
                .user(user)
                .title(request.title())
                .amount(request.amount())
                .recurrence(Recurrence.valueOf(request.recurrence().toUpperCase()))
                .remindDay(request.remindDay())
                .remindDate(request.remindDate())
                .daysBefore(request.daysBefore() != null ? request.daysBefore() : 1)
                .build();

        reminder = reminderRepository.save(reminder);
        return toResponse(reminder);
    }

    @Transactional
    public void toggleReminder(UUID userId, UUID reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("Recordatorio no encontrado"));

        if (!reminder.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Recordatorio no encontrado");
        }

        reminder.setIsActive(!reminder.getIsActive());
        reminderRepository.save(reminder);
    }

    @Transactional
    public void deleteReminder(UUID userId, UUID reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("Recordatorio no encontrado"));

        if (!reminder.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Recordatorio no encontrado");
        }

        reminderRepository.delete(reminder);
    }

    private ReminderResponse toResponse(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getAmount(),
                reminder.getRecurrence().name(),
                reminder.getRemindDay(),
                reminder.getRemindDate(),
                reminder.getDaysBefore(),
                reminder.getIsActive(),
                reminder.getLastSentAt(),
                reminder.getCreatedAt()
        );
    }
}
