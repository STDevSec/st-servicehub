import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

export interface Session {
  accessToken: string;
  userId: number;
  name: string;
  role: 'ADMIN' | 'AGENT' | 'CUSTOMER';
}

/**
 * Guarda la sesión solo en memoria: al recargar la página hay que entrar de nuevo,
 * pero el token no queda en localStorage, donde un ataque XSS podría leerlo.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly current = signal<Session | null>(null);

  readonly session = this.current.asReadonly();
  readonly isStaff = computed(() => ['ADMIN', 'AGENT'].includes(this.current()?.role ?? ''));

  login(email: string, password: string): Observable<Session> {
    return this.http
      .post<Session>('/api/v1/auth/login', { email, password })
      .pipe(tap((session) => this.current.set(session)));
  }

  logout(): void {
    this.current.set(null);
    this.router.navigateByUrl('/login');
  }
}
