import { DatePipe } from '@angular/common';
import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { interval, Subscription } from 'rxjs';
import { ConversationService } from '../../services/conversation.service';
import { ClientService } from '../../services/client.service';
import { PrestataireService } from '../../services/prestataire.service';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';
import { Prestataire } from '../../models/prestataire';
import { Conversation } from '../../models/conversation';
import { Client } from '../../models/client';

const INTERVALLE_ACTUALISATION_MS = 3000;

@Component({
  selector: 'app-messagerie',
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './messagerie.html',
  styleUrl: './messagerie.css',
})
export class Messagerie implements OnInit, OnDestroy {
  private route = inject(ActivatedRoute);
  private conversationService = inject(ConversationService);
  private clientService = inject(ClientService);
  private prestataireService = inject(PrestataireService);
  private auth = inject(AuthService);

  modePrestataire = false;   // true sur /prestataire/:id/messagerie
  monId?: number;
  idContacte?: number;
  prestataireContacte?: Prestataire;

  conversations: Conversation[] = [];
  selection?: Conversation;
  nouveauMessage = '';
  erreur = '';

  client: Client = { prenom: '', nom: '', email: '', telephone: '' };

  private suivi?: Subscription;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.modePrestataire = true;
      this.monId = Number(id);
      this.demarrerSuivi();
      return;
    }

    const idContacte = this.route.snapshot.paramMap.get('idPrestataire');
    if (idContacte) {
      this.idContacte = Number(idContacte);
      this.prestataireService.trouver(this.idContacte).subscribe(p => this.prestataireContacte = p);
    }

    const s = this.auth.session();
    if (s?.role === 'CLIENT' && s.id) {
      this.monId = s.id;
      this.client = { prenom: s.prenom, nom: s.nom, email: s.email, telephone: s.telephone ?? '' };
      this.demarrerSuivi();
    }
  }

  ngOnDestroy(): void {
    this.suivi?.unsubscribe();
  }

  // Client non connecté : le back le retrouve par son email ou le crée, et renvoie son id
  identifier(): void {
    this.erreur = '';
    if (!this.client.prenom.trim() || !this.client.nom.trim() || !this.client.email.trim()) {
      this.erreur = 'Le prénom, le nom et l\'email sont obligatoires.';
      return;
    }
    this.clientService.identifier(this.client).subscribe({
      next: (c) => {
        this.auth.ouvrirClient(c);
        this.monId = c.id;
        this.demarrerSuivi();
      },
      error: (err) => this.erreur = messageErreur(err, 'Une erreur est survenue.')
    });
  }

  // on interroge le back toutes les 3 secondes
  private demarrerSuivi(): void {
    this.chargerConversations();
    this.suivi?.unsubscribe();
    this.suivi = interval(INTERVALLE_ACTUALISATION_MS).subscribe(() => this.chargerConversations());
  }

  chargerConversations(): void {
    if (!this.monId) {
      return;
    }
    const appel = this.modePrestataire
      ? this.conversationService.listerParPrestataire(this.monId)
      : this.conversationService.listerParClient(this.monId);

    appel.subscribe({
      next: (liste) => {
        this.conversations = [...liste].sort((a, b) => this.dernierHorodatage(b).localeCompare(this.dernierHorodatage(a)));

        this.selection = this.conversations.find(c => c.id === this.selection?.id)
          ?? this.conversations.find(c => c.prestataire.id === this.idContacte)
          ?? (this.idContacte ? undefined : this.conversations[0]);
      },
      error: () => { /* on réessaiera au prochain passage */ }
    });
  }

  private dernierHorodatage(c: Conversation): string {
    return c.messages.length ? c.messages[c.messages.length - 1].dateEnvoi : '';
  }

  envoyer(): void {
    this.erreur = '';
    const texte = this.nouveauMessage.trim();
    if (!texte || !this.monId) {
      return;
    }

    const apres = {
      next: () => {
        this.nouveauMessage = '';
        this.chargerConversations();
      },
      error: (err: unknown) => this.erreur = messageErreur(err, "Le message n'a pas pu être envoyé.")
    };

    if (this.selection) {
      this.conversationService.envoyerMessage(this.selection.id, this.monId, texte).subscribe(apres);
    } else if (this.idContacte) {
      this.conversationService.demarrer(this.monId, this.idContacte, texte).subscribe({
        next: (c) => {
          this.selection = c;
          apres.next();
        },
        error: apres.error
      });
    }
  }

  interlocuteur(c: Conversation): Client | Prestataire {
    return this.modePrestataire ? c.client : c.prestataire;
  }
}
