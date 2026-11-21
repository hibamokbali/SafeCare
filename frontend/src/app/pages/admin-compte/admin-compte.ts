import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Prestataire, StatutCompte } from '../../models/prestataire';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { CarteLocalisation } from '../../shared/carte-localisation';
import { StatutCompteTag } from '../../shared/statut-compte';
import { ouvrirDocument } from '../../services/documents';
import { AuthService } from '../../services/auth.service';
import { AdminService } from '../../services/admin.service';
import { BadgeNiveau } from '../../shared/badge';
@Component({
  selector: 'app-admin-compte',
  imports: [DatePipe, DecimalPipe, FormsModule, RouterLink, CarteLocalisation, StatutCompteTag, BadgeNiveau],
  templateUrl: './admin-compte.html',
  styleUrl: './admin-compte.css',
})
export class AdminCompte implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(PrestataireService);
  private auth = inject(AuthService);
  private admin = inject(AdminService);

  prestataire?: Prestataire;
  erreur = '';
  message = '';
  enCours = false;

  // points saisis par critère (id du critère → points) et critère en cours d'enregistrement
  saisies: Record<number, number> = {};
  critereEnCours?: number;
  messageCritere = '';
  erreurCritere = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.service.trouver(id).subscribe({
      next: (p) => { this.prestataire = p; this.initialiserSaisies(p); },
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

  private initialiserSaisies(p: Prestataire): void {
    for (const c of p.criteres ?? []) {
      this.saisies[c.id] = c.points;
    }
  }

  // Note un critère après vérification des documents ; le back recalcule le score et le badge
  noterCritere(critereId: number, libelle: string): void {
    if (!this.prestataire) {
      return;
    }
    this.erreurCritere = '';
    this.messageCritere = '';
    this.critereEnCours = critereId;
    this.admin.noterCritere(critereId, Number(this.saisies[critereId] ?? 0), this.auth.session()!.id!).subscribe({
      next: (p) => {
        // on garde les champs du profil déjà chargés et on met à jour score, badge et critères
        Object.assign(this.prestataire!, {
          score: p.score, badge: p.badge, noteMoyenne: p.noteMoyenne, penalite: p.penalite, criteres: p.criteres
        });
        this.initialiserSaisies(p);
        this.critereEnCours = undefined;
        this.messageCritere = `« ${libelle} » enregistré. Nouveau score : ${p.score} / 20.`;
      },
      error: (err) => {
        this.erreurCritere = messageErreur(err, "Le critère n'a pas pu être noté.");
        this.critereEnCours = undefined;
      }
    });
  }
}
