package com.stdevsec.servicehub.ticket;

/** Convierte entre lo que viaja por la API y lo que se guarda. */
public final class TicketMapper {

    private TicketMapper() {
    }

    /** @param clientId cliente ya comprobado, no el que llegó en la petición */
    public static Ticket toEntity(CreateTicketRequest request, Long clientId, Long authorId) {
        return new Ticket(request.title().strip(), request.description().strip(), request.priority(), clientId,
                authorId);
    }

    public static TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(), ticket.getStatus(),
                ticket.getPriority(), ticket.getClientId(), ticket.getAuthorId(), ticket.getAssigneeId(),
                ticket.getCreatedAt());
    }

    public static CommentResponse toResponse(TicketComment comment) {
        return new CommentResponse(comment.getId(), comment.getAuthorId(), comment.getAuthorRole(),
                comment.getBody(), comment.getCreatedAt());
    }
}
