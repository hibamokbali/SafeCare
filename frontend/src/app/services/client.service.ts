import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Client } from '../models/client';

@Injectable({ providedIn: 'root' })
export class ClientService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/clients`;

  identifier(client: Client): Observable<Client> {
    return this.http.post<Client>(this.url, client);
  }
    inscrire(client: Client, motDePasse: string): Observable<Client> {
    return this.http.post<Client>(`${this.url}/inscription`, { ...client, motDePasse });
  }
}
