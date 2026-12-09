package com.stdevsec.servicehub.ticket;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Mensaje dentro de un ticket. Guarda el rol que tenía quien lo escribió. */
@Entity
@Table(name = "ticket_comments")
public class TicketComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ticketId;

    @Column(nullable = false)
    private Long authorId;

    @Column(nullable = false, length = 20)
    private String authorRole;

    @Column(nullable = false, length = 1000)
    private String body;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected TicketComment() {
        // Lo necesita JPA
    }

    public TicketComment(Long ticketId, CurrentUser author, String body) {
        this.ticketId = ticketId;
        this.authorId = author.id();
        this.authorRole = author.role();
        this.body = body;
    }

    public Long getId() {
        return id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public String getBody() {
        return body;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
