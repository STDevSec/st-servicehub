package com.stdevsec.servicehub.ticket;

import java.time.Instant;

/** Lo que la API muestra de un ticket. */
public record TicketResponse(Long id, String title, String description, TicketStatus status,
        TicketPriority priority, Long clientId, Long authorId, Long assigneeId, Instant createdAt) {
}
