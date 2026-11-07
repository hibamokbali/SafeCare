import { inject, Injectable } from '@angular/core';
import { Conversation, Message } from '../models/conversation';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment.development';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class ConversationService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/conversations`;

  // US-04 : 1er message → trouve ou crée la conversation
  // Le back attend des @RequestParam : on envoie les données dans l'URL, pas dans le corps
  demarrer(expediteurId: number, destinataireId: number, message: string): Observable<Conversation> {
    return this.http.post<Conversation>(this.url, null,
      { params: { expediteurId, destinataireId, message } });
  }

  envoyerMessage(conversationId: number, expediteurId: number, contenu: string): Observable<Message> {
    return this.http.post<Message>(`${this.url}/${conversationId}/messages`, null,
      { params: { expediteurId, contenu } });
  }

  trouver(id: number): Observable<Conversation> {
    return this.http.get<Conversation>(`${this.url}/${id}`);
  }

  listerParPrestataire(prestataireId: number): Observable<Conversation[]> {
    return this.http.get<Conversation[]>(this.url, { params: { prestataireId } });
  }

  listerParVisiteur(visiteurId: number): Observable<Conversation[]> {
    return this.http.get<Conversation[]>(this.url, { params: { visiteurId } });
  }
  
}
