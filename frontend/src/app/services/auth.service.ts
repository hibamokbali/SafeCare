import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Client } from '../models/client';
import { Prestataire } from '../models/prestataire';

export type Role = 'ADMIN' | 'CLIENT' | 'PRESTATAIRE';

export interface Session {
  role: Role;
  id?: number;
  prenom: string;
  nom: string;
  email: string;
  telephone?: string;
}

const CLE_SESSION = 'safecare.session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/auth`;

  readonly session = signal<Session | null>(this.lireSession());
  readonly role = computed(() => this.session()?.role ?? null);

  connecter(email: string, motDePasse: string): Observable<Session> {
    return this.http
      .post<Session>(`${this.api}/connexion`, { email: email.trim(), motDePasse })
      .pipe(map(u => this.ouvrir({
        role: u.role, id: u.id, prenom: u.prenom, nom: u.nom, email: u.email, telephone: u.telephone
      })));
  }

  ouvrirClient(c: Client): Session {
    return this.ouvrir({
      role: 'CLIENT', id: c.id, prenom: c.prenom, nom: c.nom, email: c.email, telephone: c.telephone
    });
  }

  ouvrirPrestataire(p: Prestataire): Session {
    return this.ouvrir({
      role: 'PRESTATAIRE', id: p.id, prenom: p.prenom, nom: p.nom, email: p.email, telephone: p.telephone
    });
  }

  deconnecter(): void {
    localStorage.removeItem(CLE_SESSION);
    this.session.set(null);
  }

  private ouvrir(s: Session): Session {
    try { localStorage.setItem(CLE_SESSION, JSON.stringify(s)); } catch { /* stockage indisponible */ }
    this.session.set(s);
    return s;
  }

  private lireSession(): Session | null {
    try {
      const brut = localStorage.getItem(CLE_SESSION);
      return brut ? JSON.parse(brut) as Session : null;
    } catch {
      return null;
    }
  }
}