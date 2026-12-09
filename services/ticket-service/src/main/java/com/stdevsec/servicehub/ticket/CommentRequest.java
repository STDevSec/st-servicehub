package com.stdevsec.servicehub.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Comentario nuevo. */
public record CommentRequest(
        @NotBlank(message = "Escribe un comentario")
        @Size(max = 1000, message = "Máximo 1000 caracteres")
        String body) {
}
