import { Routes } from '@angular/router';

import { loggedInGuard, staffGuard } from './auth/auth.guards';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'tickets' },
  { path: 'login', loadComponent: () => import('./auth/login').then((m) => m.Login) },
  {
    path: 'tickets',
    canActivate: [loggedInGuard],
    children: [
      { path: '', loadComponent: () => import('./tickets/ticket-list').then((m) => m.TicketList) },
      { path: 'new', loadComponent: () => import('./tickets/ticket-form').then((m) => m.TicketForm) },
      { path: ':id', loadComponent: () => import('./tickets/ticket-detail').then((m) => m.TicketDetail) },
    ],
  },
  {
    path: 'clients',
    canActivate: [loggedInGuard, staffGuard],
    loadComponent: () => import('./clients/client-list').then((m) => m.ClientList),
  },
  { path: '**', redirectTo: 'tickets' },
];
