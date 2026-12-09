package com.stdevsec.servicehub.identity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "Escribe tu correo")
        @Email(message = "Escribe un correo válido")
        @Size(max = 255, message = "Máximo 255 caracteres")
        String email,

        @NotBlank(message = "Escribe tu contraseña")
        @Size(max = 72, message = "Máximo 72 caracteres")
        String password) {

    /** Evita que la contraseña termine en un log. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
