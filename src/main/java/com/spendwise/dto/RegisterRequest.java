package com.spendwise.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "El email es requerido")
        @Email(message = "El email debe ser válido")
        String email,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "El nombre completo es requerido")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String fullName,

        @Size(min = 3, max = 3, message = "La moneda debe ser un código ISO de 3 letras")
        String currency
) {
}
