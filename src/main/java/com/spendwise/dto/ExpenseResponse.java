package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        BigDecimal amount,
        String description,
        LocalDate expenseDate,
        String source,
        CategoryResponse category,
        OffsetDateTime createdAt
) {
}
