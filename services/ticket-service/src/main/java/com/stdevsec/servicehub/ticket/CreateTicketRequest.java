package com.stdevsec.servicehub.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear un ticket.
 *
 * @param clientId solo lo usa el personal; para una persona cliente se toma de su token
 */
public record CreateTicketRequest(
        @NotBlank(message = "Escribe un título para continuar")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String title,

        @NotBlank(message = "Cuéntanos qué pasa")
        @Size(max = 2000, message = "Máximo 2000 caracteres")
        String description,

        @NotNull(message = "Elige una prioridad")
        TicketPriority priority,

        Long clientId) {
}
