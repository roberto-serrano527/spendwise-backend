package com.spendwise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCurrencyRequest(
        @NotBlank(message = "La divisa es requerida")
        @Size(min = 3, max = 3, message = "La divisa debe tener 3 caracteres")
        String currency
) {
}
