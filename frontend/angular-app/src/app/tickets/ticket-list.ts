import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { PRIORITY_LABELS, STATUS_LABELS, TicketService } from './ticket.service';

@Component({
  selector: 'app-ticket-list',
  imports: [RouterLink],
  template: `
    <div class="row">
      <h1>Tickets</h1>
      <a class="button" routerLink="/tickets/new">Pedir ayuda</a>
    </div>

    @if (tickets.error()) {
      <p class="error" role="alert">No pudimos cargar los tickets.</p>
      <button type="button" (click)="tickets.reload()">Intentar de nuevo</button>
    } @else if (tickets.isLoading()) {
      <p role="status">Cargando tickets…</p>
    } @else {
      <ul class="list">
        @for (ticket of tickets.value(); track ticket.id) {
          <li>
            <a class="card row" [routerLink]="['/tickets', ticket.id]">
              <span><small>Folio {{ ticket.id }}</small><strong>{{ ticket.title }}</strong></span>
              <span>
                <span class="tag">{{ statusLabels[ticket.status] }}</span>
                <small>Prioridad {{ priorityLabels[ticket.priority].toLowerCase() }}</small>
              </span>
            </a>
          </li>
        } @empty {
          <li>No hay tickets todavía.</li>
        }
      </ul>
    }
  `,
})
export class TicketList {
  protected readonly tickets = inject(TicketService).list();
  protected readonly statusLabels = STATUS_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;
}
