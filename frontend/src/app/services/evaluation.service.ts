import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { DemandeEvaluation, Evaluation } from '../models/evaluation';

@Injectable({ providedIn: 'root' })
export class EvaluationService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  evaluer(reservationId: number, clientId: number, demande: DemandeEvaluation): Observable<Evaluation> {
    return this.http.post<Evaluation>(`${this.api}/reservations/${reservationId}/evaluation`, demande,
      { params: { clientId } });
  }

  // Le back répond 404 tant que la réservation n'est pas évaluée : on renvoie alors null
  deLaReservation(reservationId: number): Observable<Evaluation | null> {
    return this.http.get<Evaluation>(`${this.api}/reservations/${reservationId}/evaluation`)
      .pipe(catchError(() => of(null)));
  }

  duPrestataire(prestataireId: number): Observable<Evaluation[]> {
    return this.http.get<Evaluation[]>(`${this.api}/prestataires/${prestataireId}/evaluations`);
  }
}
