package com.stdevsec.servicehub.ticket;

/** Estados de un ticket y los cambios permitidos entre ellos. */
public enum TicketStatus {
    OPEN, IN_PROGRESS, RESOLVED, CLOSED;

    /** Un ticket resuelto puede volver a atenderse; uno cerrado ya no cambia. */
    public boolean canChangeTo(TicketStatus next) {
        return switch (this) {
            case OPEN -> next == IN_PROGRESS;
            case IN_PROGRESS -> next == RESOLVED;
            case RESOLVED -> next == IN_PROGRESS || next == CLOSED;
            case CLOSED -> false;
        };
    }
}
