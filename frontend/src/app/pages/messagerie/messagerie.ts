import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ConversationService } from '../../services/conversation.service';
import { VisiteurService } from '../../services/visiteur.service';
import { PrestataireService } from '../../services/prestataire.service';
import { Prestataire } from '../../models/prestataire';
import { Conversation } from '../../models/conversation';
import { Visiteur } from '../../models/visiteur';

@Component({
  selector: 'app-messagerie',
  imports: [FormsModule,DatePipe],
  templateUrl: './messagerie.html',
  styleUrl: './messagerie.css',
})
export class Messagerie implements OnInit {
  private route = inject(ActivatedRoute);
  private conversationService = inject(ConversationService);
  private visiteurService = inject(VisiteurService);
  private prestataireService = inject(PrestataireService);

  modePrestataire = false;             // true sur /prestataire/:id/messagerie
  monId?: number;                      // id de la personne qui écrit
  prestataireContacte?: Prestataire;   // visiteur : prestataire choisi avec « Contacter »

  conversations: Conversation[] = [];
  selection?: Conversation;            // conversation ouverte à droite
  nouveauMessage = '';
  erreur = '';

  visiteur: Visiteur = { prenom: '', nom: '', email: '', telephone: '' };

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      // Prestataire : son id est dans l'URL
      this.modePrestataire = true;
      this.monId = Number(id);
      this.chargerConversations();
    } else {
      // Visiteur : on charge le prestataire qu'il veut contacter
      const idContacte = Number(this.route.snapshot.paramMap.get('idPrestataire'));
      this.prestataireService.trouver(idContacte).subscribe(p => this.prestataireContacte = p);
    }
  }

  // Visiteur : le back le retrouve par son email ou le crée, et renvoie son id
  identifier(): void {
    this.erreur = '';     
    this.visiteurService.identifier(this.visiteur).subscribe({
      next: (v) => {
        this.monId = v.id;
        this.chargerConversations();
      },
      error: (err) => this.erreur = err.error?.message || 'Une erreur est survenue.'
    });
  }

  chargerConversations(): void {
    const appel = this.modePrestataire
      ? this.conversationService.listerParPrestataire(this.monId!)
      : this.conversationService.listerParVisiteur(this.monId!);

    appel.subscribe(liste => {
      this.conversations = liste;
      // Garde la conversation ouverte ; sinon ouvre celle du prestataire contacté (visiteur)
      // ou la première de la liste (prestataire)
      this.selection = liste.find(c => c.id === this.selection?.id)
        ?? liste.find(c => c.prestataire.id === this.prestataireContacte?.id)
        ?? (this.modePrestataire ? liste[0] : undefined);
    });
  }

  // Le back retrouve la conversation (ou la crée au 1er message) et ajoute le message
  envoyer(): void {
      this.erreur = '';
    const destinataire = this.selection ? this.interlocuteur(this.selection) : this.prestataireContacte;
    this.conversationService.demarrer(this.monId!, destinataire!.id!, this.nouveauMessage).subscribe({
      next: (c) => {
        this.selection = c;
        this.nouveauMessage = '';
        this.chargerConversations();   // met à jour la liste de gauche
      },
      error: (err) => this.erreur = err.error?.message || "Le message n'a pas pu être envoyé."
    });
  }

  // La personne en face : le prestataire pour le visiteur, le visiteur pour le prestataire
  interlocuteur(c: Conversation): Visiteur | Prestataire {
    return this.modePrestataire ? c.visiteur : c.prestataire;
  }

}
