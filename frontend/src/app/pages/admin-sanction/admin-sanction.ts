import { DecimalPipe } from '@angular/common';
import { Component, HostListener, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { badgePourScore } from '../../models/badge';
import { Prestataire } from '../../models/prestataire';
import { AdminService } from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { BadgeNiveau } from '../../shared/badge';

// US-22 : retirer des points à un prestataire, puis afficher le nouveau score et le nouveau badge
@Component({
  selector: 'app-admin-sanction',
  imports: [DecimalPipe, FormsModule, RouterLink, BadgeNiveau],
  templateUrl: './admin-sanction.html',
  styleUrl: './admin-sanction.css',
})
export class AdminSanction implements OnInit {
  private route = inject(ActivatedRoute);
  private prestataireService = inject(PrestataireService);
  private admin = inject(AdminService);
  private auth = inject(AuthService);

  prestataire?: Prestataire;
  points = 1;
  confirmation = false;
  enCours = false;
  erreur = '';
  resultat?: { score: number; badge: string; retires: number };

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.prestataireService.score(id).subscribe({
      next: (p) => this.prestataire = p,
      error: (err) => this.erreur = messageErreur(err, 'Prestataire introuvable.')
    });
  }

  get score(): number { return this.prestataire?.score ?? 0; }

  // aperçu avant de valider : même règle que le back (score = max(0, score − points))
  get nouveauScore(): number { return Math.max(0, Math.round((this.score - this.points) * 10) / 10); }
  get nouveauBadge() { return badgePourScore(this.nouveauScore); }
  get ancienBadge() { return badgePourScore(this.score); }
  get pointsValides(): boolean { return Number.isFinite(this.points) && this.points > 0; }

  ajuster(delta: number): void {
    this.points = Math.max(0.5, Math.round(((Number(this.points) || 0) + delta) * 10) / 10);
  }

  demander(): void {
    this.erreur = '';
    this.resultat = undefined;
    if (!this.pointsValides) {
      this.erreur = 'Saisissez un nombre de points supérieur à 0.';
      return;
    }
    this.confirmation = true;
  }

  appliquer(): void {
    if (!this.prestataire) {
      return;
    }
    this.enCours = true;
    const retires = Number(this.points);
    this.admin.sanctionner(this.prestataire.id, retires, this.auth.session()!.id!).subscribe({
      next: (p) => {
        // le back renvoie le prestataire avec son nouveau score et son nouveau badge
        this.prestataire = { ...this.prestataire!, score: p.score, badge: p.badge, penalite: p.penalite, noteMoyenne: p.noteMoyenne };
        this.resultat = { score: p.score ?? 0, badge: p.badge ?? 'AUCUN', retires };
        this.points = 1;
        this.confirmation = false;
        this.enCours = false;
      },
      error: (err) => {
        this.erreur = messageErreur(err, "La sanction n'a pas pu être appliquée.");
        this.confirmation = false;
        this.enCours = false;
      }
    });
  }

  @HostListener('document:keydown.escape')
  fermer(): void {
    if (!this.enCours) {
      this.confirmation = false;
    }
  }
}
