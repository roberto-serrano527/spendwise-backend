package com.spendwise.dto;

import jakarta.validation.constraints.NotBlank;

public record TelegramLinkRequest(
        @NotBlank(message = "El código de vinculación es requerido")
        String linkCode
) {
}
