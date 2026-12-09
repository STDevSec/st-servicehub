import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from './auth/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    @if (auth.session(); as session) {
      <header>
        <strong>ST ServiceHub</strong>
        <nav>
          <a routerLink="/tickets" routerLinkActive="active">Tickets</a>
          @if (auth.isStaff()) {
            <a routerLink="/clients" routerLinkActive="active">Clientes</a>
          }
        </nav>
        <span>{{ session.name }}</span>
        <button type="button" class="secondary" (click)="auth.logout()">Salir</button>
      </header>
    }
    <main><router-outlet /></main>
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
}
