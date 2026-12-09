package com.stdevsec.servicehub.ticket;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API de tickets. Aquí solo se habla HTTP; las reglas están en {@link TicketService}. */
@RestController
@RequestMapping("/api/v1/tickets")
@PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CUSTOMER')")
public class TicketController {

    private static final String STAFF_ONLY = "hasAnyRole('ADMIN', 'AGENT')";

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public List<TicketResponse> findAll(@AuthenticationPrincipal Jwt token) {
        return service.findAll(CurrentUser.from(token));
    }

    @GetMapping("/{id}")
    public TicketResponse findById(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        return service.findById(id, CurrentUser.from(token));
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal Jwt token) {
        var ticket = service.create(request, CurrentUser.from(token), token.getTokenValue());
        return ResponseEntity.created(URI.create("/api/v1/tickets/" + ticket.id())).body(ticket);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize(STAFF_ONLY)
    public TicketResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request,
            @AuthenticationPrincipal Jwt token) {
        return service.changeStatus(id, request.status(), CurrentUser.from(token));
    }

    @PutMapping("/{id}/assignee/me")
    @PreAuthorize(STAFF_ONLY)
    public TicketResponse assignToMe(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        return service.assignToMe(id, CurrentUser.from(token));
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> findComments(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        return service.findComments(id, CurrentUser.from(token));
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal Jwt token) {
        return service.addComment(id, request, CurrentUser.from(token));
    }
}
