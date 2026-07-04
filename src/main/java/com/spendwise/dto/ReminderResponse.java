package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReminderResponse(
        UUID id,
        String title,
        BigDecimal amount,
        String recurrence,
        Short remindDay,
        LocalDate remindDate,
        short daysBefore,
        boolean isActive,
        OffsetDateTime lastSentAt,
        OffsetDateTime createdAt
) {
}
