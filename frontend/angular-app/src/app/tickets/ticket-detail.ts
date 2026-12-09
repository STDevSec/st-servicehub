import { DatePipe } from '@angular/common';
import { Component, inject, input, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AuthService } from '../auth/auth.service';
import { problemMessage } from '../problem';
import {
  NEXT_STATUSES,
  PRIORITY_LABELS,
  STATUS_LABELS,
  TicketComment,
  TicketService,
  TicketStatus,
} from './ticket.service';

@Component({
  selector: 'app-ticket-detail',
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  template: `
    <a routerLink="/tickets">← Volver</a>

    @if (ticket.error()) {
      <p class="error" role="alert">{{ message(ticket.error()) }}</p>
    } @else if (ticket.value(); as data) {
      <article class="card">
        <small>Folio {{ data.id }} · {{ data.createdAt | date: 'dd/MM/yyyy HH:mm' }}</small>
        <h1>{{ data.title }}</h1>
        <p class="text">{{ data.description }}</p>
        <p>
          <span class="tag">{{ statusLabels[data.status] }}</span>
          Prioridad {{ priorityLabels[data.priority].toLowerCase() }} ·
          {{ data.assigneeId === null ? 'Sin asignar' : data.assigneeId === userId ? 'Lo atiendes tú' : 'Asignado' }}
        </p>

        @if (isStaff() && data.status !== 'CLOSED') {
          <div class="actions">
            @if (data.assigneeId !== userId) {
              <button type="button" [disabled]="sending()" (click)="assignToMe(data.id)">Yo lo atiendo</button>
            }
            @for (status of nextStatuses[data.status]; track status) {
              <button type="button" class="secondary" [disabled]="sending()" (click)="changeStatus(data.id, status)">
                Pasar a “{{ statusLabels[status] }}”
              </button>
            }
          </div>
        }
        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
      </article>

      <h2>Comentarios</h2>
      @if (comments.error()) {
        <p class="error" role="alert">No pudimos cargar los comentarios.</p>
      } @else {
        <ul class="list">
          @for (comment of comments.value(); track comment.id) {
            <li class="card">
              <small>{{ authorLabel(comment) }} · {{ comment.createdAt | date: 'dd/MM/yyyy HH:mm' }}</small>
              <p class="text">{{ comment.body }}</p>
            </li>
          } @empty {
            <li>Aún no hay comentarios.</li>
          }
        </ul>
      }

      @if (data.status !== 'CLOSED') {
        <form (submit)="addComment($event, data.id)">
          <label for="comment">Agregar comentario</label>
          <textarea id="comment" [formControl]="newComment" rows="2" maxlength="1000"></textarea>
          <button type="submit" [disabled]="sending()">Enviar</button>
        </form>
      }
    } @else {
      <p role="status">Cargando ticket…</p>
    }
  `,
})
export class TicketDetail {
  private readonly service = inject(TicketService);
  private readonly auth = inject(AuthService);

  /** Viene de la ruta /tickets/:id */
  readonly id = input.required<string>();

  protected readonly ticket = this.service.get(this.id);
  protected readonly comments = this.service.comments(this.id);
  protected readonly isStaff = this.auth.isStaff;
  protected readonly userId = this.auth.session()?.userId;
  protected readonly error = signal('');
  protected readonly sending = signal(false);
  protected readonly newComment = new FormControl('', { nonNullable: true });
  protected readonly statusLabels = STATUS_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;
  protected readonly nextStatuses = NEXT_STATUSES;
  protected readonly message = problemMessage;

  protected assignToMe(id: number): void {
    this.send(this.service.assignToMe(id), () => this.ticket.reload());
  }

  protected changeStatus(id: number, status: TicketStatus): void {
    this.send(this.service.changeStatus(id, status), () => this.ticket.reload());
  }

  protected addComment(event: Event, id: number): void {
    event.preventDefault();
    const body = this.newComment.value.trim();
    if (!body) {
      this.error.set('Escribe un comentario.');
      return;
    }
    this.send(this.service.addComment(id, body), () => {
      this.newComment.reset();
      this.comments.reload();
    });
  }

  protected authorLabel(comment: TicketComment): string {
    if (comment.authorId === this.userId) {
      return 'Tú';
    }
    return comment.authorRole === 'CUSTOMER' ? 'Cliente' : 'Soporte';
  }

  private send(request: Observable<unknown>, done: () => void): void {
    this.error.set('');
    this.sending.set(true);
    request.subscribe({
      next: () => {
        this.sending.set(false);
        done();
      },
      error: (error) => {
        this.error.set(problemMessage(error));
        this.sending.set(false);
      },
    });
  }
}
