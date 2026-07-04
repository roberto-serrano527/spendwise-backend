package com.spendwise.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseRequest(
        @NotNull(message = "El monto es requerido")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
        BigDecimal amount,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
        String description,

        UUID categoryId,

        LocalDate expenseDate
) {
}
