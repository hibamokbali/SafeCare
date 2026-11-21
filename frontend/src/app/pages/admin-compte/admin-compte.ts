import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Prestataire, StatutCompte } from '../../models/prestataire';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { CarteLocalisation } from '../../shared/carte-localisation';
import { StatutCompteTag } from '../../shared/statut-compte';
import { ouvrirDocument } from '../../services/documents';
import { AuthService } from '../../services/auth.service';
@Component({
  selector: 'app-admin-compte',
  imports: [DatePipe, RouterLink, CarteLocalisation, StatutCompteTag],
  templateUrl: './admin-compte.html',
  styleUrl: './admin-compte.css',
})
export class AdminCompte implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(PrestataireService);
  private auth = inject(AuthService);

  prestataire?: Prestataire;
  erreur = '';
  message = '';
  enCours = false;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.service.trouver(id).subscribe({
      next: (p) => this.prestataire = p,
      error: () => this.erreur = 'Prestataire introuvable.'
    });
  }
    ouvrir(documentId: number | undefined, nom: string): void {
    if (documentId !== undefined) {
      this.erreur = '';
      ouvrirDocument(this.service.telechargerDocument(documentId), nom, (m) => this.erreur = m);
    }
  }
  decider(statut: StatutCompte): void {
    if (!this.prestataire) {
      return;
    }
    const verbe = statut === 'APPROUVE' ? 'approuver' : 'refuser';
    if (!confirm(`Voulez-vous ${verbe} le compte de ${this.prestataire.prenom} ${this.prestataire.nom} ?`)) {
      return;
    }
    this.erreur = '';
    this.message = '';
    this.enCours = true;
    this.service.changerStatut(this.prestataire, statut, this.auth.session()!.id!).subscribe({
      next: (p) => {
        this.prestataire = p;
        this.enCours = false;
        this.message = statut === 'APPROUVE'
          ? 'Compte approuvé : le prestataire apparaît maintenant dans la liste publique.'
          : 'Compte refusé : le prestataire reste masqué dans la liste publique.';
      },
      error: (err) => {
        this.erreur = messageErreur(err, 'Le statut du compte n\'a pas pu être modifié.');
        this.enCours = false;
      }
    });
  }
}
