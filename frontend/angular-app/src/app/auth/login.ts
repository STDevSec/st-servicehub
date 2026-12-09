import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { problemMessage } from '../problem';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  template: `
    <form class="card narrow" [formGroup]="form" (ngSubmit)="submit()">
      <h1>ST ServiceHub</h1>
      <p>Entra para ver tus solicitudes.</p>

      <label for="email">Correo</label>
      <input id="email" type="email" formControlName="email" autocomplete="username" />

      <label for="password">Contraseña</label>
      <input id="password" type="password" formControlName="password" autocomplete="current-password" />

      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <button type="submit" [disabled]="sending()">{{ sending() ? 'Entrando…' : 'Entrar' }}</button>
    </form>
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly error = signal('');
  protected readonly sending = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.error.set('Escribe tu correo y tu contraseña.');
      return;
    }
    this.error.set('');
    this.sending.set(true);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigateByUrl('/tickets'),
      error: (error) => {
        this.error.set(problemMessage(error));
        this.sending.set(false);
      },
    });
  }
}
