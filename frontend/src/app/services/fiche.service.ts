import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Animal, Enfant } from '../models/client';

@Injectable({ providedIn: 'root' })
export class FicheService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  listerEnfants(clientId: number): Observable<Enfant[]> {
    return this.http.get<Enfant[]>(`${this.api}/clients/${clientId}/enfants`);
  }
  ajouterEnfant(clientId: number, e: Enfant): Observable<Enfant> {
    return this.http.post<Enfant>(`${this.api}/clients/${clientId}/enfants`, e);
  }
  modifierEnfant(e: Enfant): Observable<Enfant> {
    return this.http.put<Enfant>(`${this.api}/enfants/${e.id}`, e);
  }
  supprimerEnfant(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/enfants/${id}`);
  }

  listerAnimaux(clientId: number): Observable<Animal[]> {
    return this.http.get<Animal[]>(`${this.api}/clients/${clientId}/animaux`);
  }
  ajouterAnimal(clientId: number, a: Animal): Observable<Animal> {
    return this.http.post<Animal>(`${this.api}/clients/${clientId}/animaux`, a);
  }
  modifierAnimal(a: Animal): Observable<Animal> {
    return this.http.put<Animal>(`${this.api}/animaux/${a.id}`, a);
  }
  supprimerAnimal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/animaux/${id}`);
  }
}
