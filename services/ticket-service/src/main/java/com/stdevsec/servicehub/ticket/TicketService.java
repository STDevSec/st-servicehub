package com.stdevsec.servicehub.ticket;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Reglas de los tickets. Una persona cliente solo ve y usa los de su organización. */
@Service
public class TicketService {

    private final TicketRepository tickets;
    private final TicketCommentRepository comments;
    private final ClientGateway clients;

    public TicketService(TicketRepository tickets, TicketCommentRepository comments, ClientGateway clients) {
        this.tickets = tickets;
        this.comments = comments;
        this.clients = clients;
    }

    public List<TicketResponse> findAll(CurrentUser user) {
        var found = user.isCustomer()
                ? tickets.findTop100ByClientIdOrderByIdDesc(user.clientId())
                : tickets.findTop100ByOrderByIdDesc();
        return found.stream().map(TicketMapper::toResponse).toList();
    }

    /** @throws ApiException 404 si no existe o es de otro cliente */
    public TicketResponse findById(Long id, CurrentUser user) {
        return TicketMapper.toResponse(getVisible(id, user));
    }

    /** @throws ApiException 400 si el personal no indica cliente; 422 o 503 según {@link ClientGateway} */
    public TicketResponse create(CreateTicketRequest request, CurrentUser user, String token) {
        var clientId = user.isCustomer() ? user.clientId() : request.clientId();
        if (clientId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Elige un cliente.");
        }
        clients.requireActive(clientId, token);
        return TicketMapper.toResponse(tickets.save(TicketMapper.toEntity(request, clientId, user.id())));
    }

    /** @throws ApiException 404 si no existe; 409 si el cambio no está permitido */
    public TicketResponse changeStatus(Long id, TicketStatus next, CurrentUser user) {
        var ticket = getVisible(id, user);
        ticket.changeStatus(next);
        return TicketMapper.toResponse(tickets.save(ticket));
    }

    /** Asigna el ticket a quien hace la petición. */
    public TicketResponse assignToMe(Long id, CurrentUser user) {
        var ticket = getVisible(id, user);
        ticket.assignTo(user.id());
        return TicketMapper.toResponse(tickets.save(ticket));
    }

    public List<CommentResponse> findComments(Long id, CurrentUser user) {
        getVisible(id, user);
        return comments.findTop200ByTicketIdOrderByIdAsc(id).stream().map(TicketMapper::toResponse).toList();
    }

    /** @throws ApiException 409 si el ticket está cerrado */
    public CommentResponse addComment(Long id, CommentRequest request, CurrentUser user) {
        getVisible(id, user).requireNotClosed();
        return TicketMapper.toResponse(comments.save(new TicketComment(id, user, request.body().strip())));
    }

    /** Un ticket ajeno responde igual que uno inexistente: así no se revela que existe. */
    private Ticket getVisible(Long id, CurrentUser user) {
        Optional<Ticket> ticket = user.isCustomer()
                ? tickets.findByIdAndClientId(id, user.clientId())
                : tickets.findById(id);
        return ticket.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No encontramos ese ticket."));
    }
}
