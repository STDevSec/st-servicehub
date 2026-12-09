import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface ClientData {
  name: string;
  contactEmail: string;
  phone: string | null;
}

export interface Client extends ClientData {
  id: number;
  active: boolean;
}

const URL = '/api/v1/clients';

/** Lleva y trae los datos de clientes. */
@Injectable({ providedIn: 'root' })
export class ClientService {
  private readonly http = inject(HttpClient);

  /** @param enabled si devuelve false, no se hace la petición */
  list(enabled: () => boolean = () => true) {
    return httpResource<Client[]>(() => (enabled() ? URL : undefined), { defaultValue: [] });
  }

  create(client: ClientData): Observable<Client> {
    return this.http.post<Client>(URL, client);
  }

  deactivate(id: number): Observable<void> {
    return this.http.delete<void>(`${URL}/${id}`);
  }
}
