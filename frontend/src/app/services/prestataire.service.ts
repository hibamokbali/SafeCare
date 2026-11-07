import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../environments/environment.development';
import { Prestataire } from '../models/prestataire';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class PrestataireService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/prestataires`;

  lister(): Observable<Prestataire[]> {
    return this.http.get<Prestataire[]>(this.url);
  }

  trouver(id: number): Observable<Prestataire> {
    return this.http.get<Prestataire>(`${this.url}/${id}`);
  }
  
}
