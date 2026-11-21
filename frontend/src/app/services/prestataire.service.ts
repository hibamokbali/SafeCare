import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { DocumentPrestataire, Prestataire, StatutCompte } from '../models/prestataire';

@Injectable({ providedIn: 'root' })
export class PrestataireService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;
  private url = `${this.api}/prestataires`;

  lister(): Observable<Prestataire[]> {
    return this.http.get<Prestataire[]>(this.url);
  }

  listerPourAdmin(adminId: number): Observable<Prestataire[]> {
    return this.http.get<Prestataire[]>(`${this.api}/admin/prestataires`, { params: { adminId } });
  }

  trouver(id: number): Observable<Prestataire> {
    return this.http.get<Prestataire>(`${this.url}/${id}`);
  }

  // US-20 : score, badge, noteMoyenne, penalite, criteres[]
  score(id: number): Observable<Prestataire> {
    return this.http.get<Prestataire>(`${this.url}/${id}/score`);
  }

  // le back a deux URL selon le type
  creer(p: Partial<Prestataire>): Observable<Prestataire> {
    return this.http.post<Prestataire>(`${this.api}/${this.pointEntree(p)}`, this.corps(p));
  }

  modifier(p: Partial<Prestataire>): Observable<Prestataire> {
    return this.http.put<Prestataire>(`${this.api}/${this.pointEntree(p)}/${p.id}`, this.corps(p));
  }

  changerStatut(p: Prestataire, statut: StatutCompte, adminId: number): Observable<Prestataire> {
    const action = statut === 'APPROUVE' ? 'approuver' : 'refuser';
    return this.http.put<Prestataire>(`${this.api}/admin/prestataires/${p.id}/${action}`, {}, { params: { adminId } });
  }

  ajouterDocument(prestataireId: number, doc: DocumentPrestataire): Observable<DocumentPrestataire> {
    return this.http.post<DocumentPrestataire>(`${this.url}/${prestataireId}/documents`, doc);
  }
  televerserPhoto(prestataireId: number, fichier: File): Observable<Prestataire> {
    const donnees = new FormData();
    donnees.append('fichier', fichier);
    return this.http.post<Prestataire>(`${this.url}/${prestataireId}/photo`, donnees);
  }

  televerserDocument(prestataireId: number, fichier: File): Observable<DocumentPrestataire> {
    const donnees = new FormData();
    donnees.append('fichier', fichier);
    return this.http.post<DocumentPrestataire>(`${this.url}/${prestataireId}/documents/televerser`, donnees);
  }

  telechargerDocument(documentId: number): Observable<Blob> {
    return this.http.get(`${this.api}/documents/${documentId}/telecharger`, { responseType: 'blob' });
  }

  supprimerDocument(documentId: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/documents/${documentId}`);
  }

  private pointEntree(p: Partial<Prestataire>): string {
    return p.type === 'PETSITTING' ? 'petsitters' : 'babysitters';
  }

  // On n'envoie que les champs que le back attend (pas les listes documents / disponibilites)
  private corps(p: Partial<Prestataire>): Record<string, unknown> {
    const commun = {
      nom: p.nom, prenom: p.prenom, email: p.email, telephone: p.telephone,
      ville: p.ville, tarifHoraire: p.tarifHoraire,
      description: p.description, photo: p.photo,
      latitude: p.latitude ?? 0, longitude: p.longitude ?? 0,
      motDePasse: p.motDePasse
    };
    return p.type === 'PETSITTING'
      ? { ...commun, typesAnimaux: p.typesAnimaux, possedeJardin: !!p.possedeJardin }
      : { ...commun, nbEnfantsMax: p.nbEnfantsMax ?? 1, premiersSecours: !!p.premiersSecours };
  }
}
