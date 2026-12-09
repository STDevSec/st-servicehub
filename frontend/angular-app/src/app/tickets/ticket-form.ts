import { Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../auth/auth.service';
import { ClientService } from '../clients/client.service';
import { problemMessage } from '../problem';
import { TicketPriority, TicketService } from './ticket.service';

@Component({
  selector: 'app-ticket-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="card" [formGroup]="form" (ngSubmit)="submit()">
      <h1>¿En qué te ayudamos?</h1>

      @if (isStaff()) {
        <label for="clientId">Cliente</label>
        <select id="clientId" formControlName="clientId">
          <option [ngValue]="null">Elige un cliente</option>
          @for (client of activeClients(); track client.id) {
            <option [ngValue]="client.id">{{ client.name }}</option>
          }
        </select>
        @if (clients.error()) {
          <p class="error" role="alert">No pudimos cargar los clientes.</p>
        }
      }

      <label for="title">Título</label>
      <input id="title" formControlName="title" maxlength="120" placeholder="No funciona mi impresora" />

      <label for="description">Cuéntanos qué pasa</label>
      <textarea id="description" formControlName="description" rows="4" maxlength="2000"></textarea>

      <label for="priority">Prioridad</label>
      <select id="priority" formControlName="priority">
        <option value="LOW">Baja</option>
        <option value="MEDIUM">Media</option>
        <option value="HIGH">Alta</option>
      </select>

      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <button type="submit" [disabled]="sending()">{{ sending() ? 'Guardando…' : 'Guardar' }}</button>
    </form>
  `,
})
export class TicketForm {
  private readonly tickets = inject(TicketService);
  private readonly router = inject(Router);

  protected readonly isStaff = inject(AuthService).isStaff;
  protected readonly clients = inject(ClientService).list(this.isStaff);
  protected readonly activeClients = computed(() =>
    this.clients.hasValue() ? this.clients.value().filter((client) => client.active) : [],
  );
  protected readonly error = signal('');
  protected readonly sending = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    clientId: [null as number | null],
    title: ['', [Validators.required, Validators.pattern(/\S/)]],
    description: ['', [Validators.required, Validators.pattern(/\S/)]],
    priority: ['MEDIUM' as TicketPriority],
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.error.set('Escribe un título y cuéntanos qué pasa.');
      return;
    }
    this.error.set('');
    this.sending.set(true);
    this.tickets.create(this.form.getRawValue()).subscribe({
      next: (ticket) => this.router.navigate(['/tickets', ticket.id]),
      error: (error) => {
        this.error.set(problemMessage(error));
        this.sending.set(false);
      },
    });
  }
}
