package com.stdevsec.servicehub.ticket;

import jakarta.validation.constraints.NotNull;

/** Nuevo estado de un ticket. */
public record ChangeStatusRequest(@NotNull(message = "Elige un estado") TicketStatus status) {
}
