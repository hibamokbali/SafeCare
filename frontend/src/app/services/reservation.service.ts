import { inject, Injectable } from '@angular/core';
import { DemandeReservation, Reservation } from '../models/reservation';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/reservations`;

  creer(prestataireId: number, clientId: number, demande: DemandeReservation): Observable<Reservation> {
    return this.http.post<Reservation>(this.url, demande, { params: { prestataireId, clientId } });
  }

  listerParPrestataire(prestataireId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(this.url, { params: { prestataireId } });
  }

  // US-18 : historique du client connecté
  listerParClient(clientId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(this.url, { params: { clientId } });
  }

  // US-17 : le back refuse (409) si la réservation est confirmée et commence dans moins de 12 h
  annulerParClient(id: number, clientId: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.url}/${id}/annuler-par-client`, {}, { params: { clientId } });
  }

  // Le back vérifie que la réservation appartient bien au prestataire connecté
  confirmer(id: number, prestataireId: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.url}/${id}/confirmer`, {}, { params: { prestataireId } });
  }

  annuler(id: number, prestataireId: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.url}/${id}/annuler`, {}, { params: { prestataireId } });
  }
}
