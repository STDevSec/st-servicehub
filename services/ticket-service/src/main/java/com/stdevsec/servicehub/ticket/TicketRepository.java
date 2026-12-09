package com.stdevsec.servicehub.ticket;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla de tickets. */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Límite conocido: devuelve los 100 más recientes; agrega paginación cuando haya más.
    List<Ticket> findTop100ByOrderByIdDesc();

    List<Ticket> findTop100ByClientIdOrderByIdDesc(Long clientId);

    Optional<Ticket> findByIdAndClientId(Long id, Long clientId);
}
