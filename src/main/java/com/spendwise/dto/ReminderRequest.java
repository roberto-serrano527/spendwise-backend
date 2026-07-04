package com.spendwise.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReminderRequest(
        @NotBlank(message = "El título es requerido")
        @Size(max = 200)
        String title,

        @DecimalMin("0.00")
        BigDecimal amount,

        @NotBlank(message = "La recurrencia es requerida")
        String recurrence,  // ONCE, MONTHLY, WEEKLY

        @Min(1) @Max(31)
        Short remindDay,

        LocalDate remindDate,

        @Min(0) @Max(30)
        Short daysBefore
) {
}
