import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Disponibilite, JourSemaine } from '../models/prestataire';

@Injectable({ providedIn: 'root' })
export class DisponibiliteService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  lister(prestataireId: number): Observable<Disponibilite[]> {
    return this.http.get<Disponibilite[]>(`${this.api}/prestataires/${prestataireId}/disponibilites`);
  }

  ajouter(prestataireId: number, d: Disponibilite): Observable<Disponibilite> {
    return this.http.post<Disponibilite>(`${this.api}/prestataires/${prestataireId}/disponibilites`, d);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/disponibilites/${id}`);
  }
}

const JOURS_JS: JourSemaine[] =
  ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];

export function jourDeLaSemaine(date: string): JourSemaine {
  return JOURS_JS[new Date(date + 'T00:00:00').getDay()];
}

export function heureCourte(h: string): string {
  return h.substring(0, 5);
}

// même règle que Disponibilite.estDisponible() côté Spring
export function creneauCouvert(dispos: Disponibilite[], jour: JourSemaine, debut: string, fin: string): boolean {
  return dispos.some(d =>
    d.jour === jour && heureCourte(d.heureDebut) <= debut && fin <= heureCourte(d.heureFin));
}
