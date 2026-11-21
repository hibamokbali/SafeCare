import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Prestataire } from '../models/prestataire';
import { Statistiques } from '../models/statistiques';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/admin`;

  // Note un critère (0 à pointsMax) : le back renvoie le prestataire avec son nouveau score et badge
  noterCritere(critereId: number, points: number, adminId: number): Observable<Prestataire> {
    return this.http.put<Prestataire>(`${this.url}/criteres/${critereId}`, {}, { params: { adminId, points } });
  }

  // US-22 : retire des points ; le back renvoie le prestataire avec son nouveau score et badge
  sanctionner(prestataireId: number, points: number, adminId: number): Observable<Prestataire> {
    return this.http.put<Prestataire>(`${this.url}/prestataires/${prestataireId}/sanctionner`, {},
      { params: { adminId, points } });
  }

  // US-21
  statistiques(adminId: number): Observable<Statistiques> {
    return this.http.get<Statistiques>(`${this.url}/statistiques`, { params: { adminId } });
  }
}
