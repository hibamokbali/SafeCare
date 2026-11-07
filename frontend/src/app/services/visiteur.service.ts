import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../environments/environment.development';
import { Visiteur } from '../models/visiteur';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class VisiteurService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/visiteurs`;

  // Visiteur identifié pendant la visite (perdu si on rafraîchit la page : pas de compte en ce sprint )
  courant?: Visiteur;

  identifier(visiteur: Visiteur): Observable<Visiteur> {
    return this.http.post<Visiteur>(this.url, visiteur);
  }
  
}
