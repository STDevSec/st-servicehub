package com.stdevsec.servicehub.ticket;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.springframework.http.HttpStatus;

/** Solicitud de soporte. Del cliente y de las personas solo guarda su identificador. */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private Long authorId;

    private Long assigneeId;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Evita que dos cambios simultáneos se sobrescriban. */
    @Version
    private Long version;

    protected Ticket() {
        // Lo necesita JPA
    }

    /** Todo ticket nuevo empieza abierto y sin asignar. */
    public Ticket(String title, String description, TicketPriority priority, Long clientId, Long authorId) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.clientId = clientId;
        this.authorId = authorId;
    }

    /** @throws ApiException 409 si ese cambio no está permitido */
    public void changeStatus(TicketStatus next) {
        if (!status.canChangeTo(next)) {
            throw new ApiException(HttpStatus.CONFLICT, "El ticket no puede pasar a ese estado.");
        }
        status = next;
    }

    /** @throws ApiException 409 si el ticket está cerrado */
    public void assignTo(Long agentId) {
        requireNotClosed();
        assigneeId = agentId;
    }

    /** @throws ApiException 409 si el ticket está cerrado */
    public void requireNotClosed() {
        if (status == TicketStatus.CLOSED) {
            throw new ApiException(HttpStatus.CONFLICT, "El ticket ya está cerrado.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
