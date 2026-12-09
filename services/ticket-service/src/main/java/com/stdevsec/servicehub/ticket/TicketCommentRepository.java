package com.stdevsec.servicehub.ticket;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a los comentarios. */
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    // Límite conocido: devuelve los primeros 200; agrega paginación cuando haya más.
    List<TicketComment> findTop200ByTicketIdOrderByIdAsc(Long ticketId);
}
