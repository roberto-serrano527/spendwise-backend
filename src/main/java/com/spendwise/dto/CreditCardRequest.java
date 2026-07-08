package com.spendwise.dto;

import com.spendwise.model.CardType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreditCardRequest(
        @NotBlank(message = "El alias es requerido")
        @Size(max = 100)
        String alias,

        @Size(min = 4, max = 4, message = "Ingresa los últimos 4 dígitos")
        String lastFourDigits,

        @NotNull(message = "El tipo de tarjeta es requerido")
        CardType cardType,

        @NotNull(message = "El día de corte es requerido")
        @Min(1) @Max(31)
        Short cutOffDay,

        @NotNull(message = "El día de pago es requerido")
        @Min(1) @Max(31)
        Short paymentDueDay,

        @DecimalMin("0.00")
        BigDecimal creditLimit
) {
}
