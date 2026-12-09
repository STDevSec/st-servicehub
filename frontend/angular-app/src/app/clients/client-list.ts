import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';

import { problemMessage } from '../problem';
import { ClientService } from './client.service';

@Component({
  selector: 'app-client-list',
  imports: [ReactiveFormsModule],
  template: `
    <h1>Clientes</h1>

    <form class="card" [formGroup]="form" (ngSubmit)="create()">
      <h2>Nuevo cliente</h2>
      <label for="name">Nombre</label>
      <input id="name" formControlName="name" maxlength="120" />
      <label for="contactEmail">Correo</label>
      <input id="contactEmail" type="email" formControlName="contactEmail" maxlength="255" />
      <label for="phone">Teléfono (opcional)</label>
      <input id="phone" type="tel" formControlName="phone" maxlength="20" />
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <button type="submit" [disabled]="sending()">Guardar cliente</button>
    </form>

    @if (clients.error()) {
      <p class="error" role="alert">No pudimos cargar los clientes.</p>
      <button type="button" (click)="clients.reload()">Intentar de nuevo</button>
    } @else if (clients.isLoading()) {
      <p role="status">Cargando clientes…</p>
    } @else {
      <ul class="list">
        @for (client of clients.value(); track client.id) {
          <li class="card row">
            <div>
              <strong>{{ client.name }}</strong>
              <small>{{ client.contactEmail }}</small>
            </div>
            @if (client.active) {
              <button type="button" class="secondary" [disabled]="sending()" (click)="deactivate(client.id)">
                Desactivar
              </button>
            } @else {
              <span class="tag">Inactivo</span>
            }
          </li>
        } @empty {
          <li>Todavía no hay clientes.</li>
        }
      </ul>
    }
  `,
})
export class ClientList {
  private readonly service = inject(ClientService);

  protected readonly clients = this.service.list();
  protected readonly error = signal('');
  protected readonly sending = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    name: ['', Validators.required],
    contactEmail: ['', [Validators.required, Validators.email]],
    phone: [''],
  });

  protected create(): void {
    if (this.form.invalid) {
      this.error.set('Escribe el nombre y un correo válido.');
      return;
    }
    const { name, contactEmail, phone } = this.form.getRawValue();
    this.send(this.service.create({ name, contactEmail, phone: phone || null }), () => this.form.reset());
  }

  protected deactivate(id: number): void {
    this.send(this.service.deactivate(id));
  }

  private send(request: Observable<unknown>, done: () => void = () => {}): void {
    this.error.set('');
    this.sending.set(true);
    request.subscribe({
      next: () => {
        done();
        this.sending.set(false);
        this.clients.reload();
      },
      error: (error) => {
        this.error.set(problemMessage(error));
        this.sending.set(false);
      },
    });
  }
}
