package com.stdevsec.servicehub.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear o editar un cliente. */
public record ClientRequest(
        @NotBlank(message = "Escribe el nombre")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String name,

        @NotBlank(message = "Escribe el correo")
        @Email(message = "Escribe un correo válido")
        @Size(max = 255, message = "Máximo 255 caracteres")
        String contactEmail,

        @Size(max = 20, message = "Máximo 20 caracteres")
        String phone) {
}
