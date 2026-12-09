import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
export type TicketPriority = 'LOW' | 'MEDIUM' | 'HIGH';

export interface NewTicket {
  title: string;
  description: string;
  priority: TicketPriority;
  clientId: number | null;
}

export interface Ticket {
  id: number;
  title: string;
  description: string;
  status: TicketStatus;
  priority: TicketPriority;
  clientId: number;
  assigneeId: number | null;
  createdAt: string;
}

export interface TicketComment {
  id: number;
  authorId: number;
  authorRole: string;
  body: string;
  createdAt: string;
}

export const STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: 'Abierto',
  IN_PROGRESS: 'En atención',
  RESOLVED: 'Resuelto',
  CLOSED: 'Cerrado',
};

export const PRIORITY_LABELS: Record<TicketPriority, string> = {
  LOW: 'Baja',
  MEDIUM: 'Media',
  HIGH: 'Alta',
};

/** Botones que se ofrecen en cada estado. El backend vuelve a revisar el cambio. */
export const NEXT_STATUSES: Record<TicketStatus, TicketStatus[]> = {
  OPEN: ['IN_PROGRESS'],
  IN_PROGRESS: ['RESOLVED'],
  RESOLVED: ['IN_PROGRESS', 'CLOSED'],
  CLOSED: [],
};

const URL = '/api/v1/tickets';

/** Lleva y trae los datos de tickets. */
@Injectable({ providedIn: 'root' })
export class TicketService {
  private readonly http = inject(HttpClient);

  list() {
    return httpResource<Ticket[]>(() => URL, { defaultValue: [] });
  }

  get(id: () => string) {
    return httpResource<Ticket>(() => `${URL}/${id()}`);
  }

  comments(id: () => string) {
    return httpResource<TicketComment[]>(() => `${URL}/${id()}/comments`, { defaultValue: [] });
  }

  create(ticket: NewTicket): Observable<Ticket> {
    return this.http.post<Ticket>(URL, ticket);
  }

  changeStatus(id: number, status: TicketStatus): Observable<Ticket> {
    return this.http.patch<Ticket>(`${URL}/${id}/status`, { status });
  }

  assignToMe(id: number): Observable<Ticket> {
    return this.http.put<Ticket>(`${URL}/${id}/assignee/me`, null);
  }

  addComment(id: number, body: string): Observable<TicketComment> {
    return this.http.post<TicketComment>(`${URL}/${id}/comments`, { body });
  }
}
