import { inject, Injectable } from '@angular/core';
import { DemandeReservation, Reservation } from '../models/reservation';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment.development';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/reservations`;

  // US-03 : POST /api/reservations?prestataireId=1
  creer(prestataireId: number, demande: DemandeReservation): Observable<Reservation> {
    return this.http.post<Reservation>(this.url, demande, { params: { prestataireId } });
  }

  // US-05 : demandes reçues par un prestataire
  listerParPrestataire(prestataireId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(this.url, { params: { prestataireId } });
  }

  confirmer(id: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.url}/${id}/confirmer`, {});
  }

  annuler(id: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.url}/${id}/annuler`, {});
  }
  
}
