package com.stdevsec.servicehub.ticket;

import java.time.Instant;

/** Lo que la API muestra de un comentario. */
public record CommentResponse(Long id, Long authorId, String authorRole, String body, Instant createdAt) {
}
