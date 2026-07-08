package com.spendwise.dto;

import com.spendwise.model.CardType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreditCardResponse(
        UUID id,
        String alias,
        String lastFourDigits,
        CardType cardType,
        short cutOffDay,
        short paymentDueDay,
        BigDecimal creditLimit,
        boolean isActive,
        OffsetDateTime createdAt
) {
}
