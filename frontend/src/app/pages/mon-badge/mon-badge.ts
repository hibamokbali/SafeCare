import { DecimalPipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { BADGES, badgeSuivant, bonusAvis, infoBadge } from '../../models/badge';
import { Prestataire } from '../../models/prestataire';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { BadgeNiveau } from '../../shared/badge';
import { Etoiles } from '../../shared/etoiles';

// US-20 : score sur 20, badge, note moyenne, pénalité et détail des critères
@Component({
  selector: 'app-mon-badge',
  imports: [DecimalPipe, BadgeNiveau, Etoiles],
  templateUrl: './mon-badge.html',
  styleUrl: './mon-badge.css',
})
export class MonBadge implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(PrestataireService);

  prestataire?: Prestataire;
  erreur = '';
  niveaux = BADGES;
  reperes = [10, 13, 16, 18];

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.service.score(id).subscribe({
      next: (p) => this.prestataire = p,
      error: (err) => this.erreur = messageErreur(err, 'Impossible de charger votre score.')
    });
  }

  get score(): number { return this.prestataire?.score ?? 0; }
  get info() { return infoBadge(this.prestataire?.badge); }
  get suivant() { return badgeSuivant(this.prestataire?.badge); }
  get manquants(): number { return this.suivant ? Math.round((this.suivant.min - this.score) * 10) / 10 : 0; }
  get noteMoyenne(): number { return this.prestataire?.noteMoyenne ?? 0; }
  get bonus(): number { return bonusAvis(this.noteMoyenne); }
  get penalite(): number { return this.prestataire?.penalite ?? 0; }
  get criteres() { return this.prestataire?.criteres ?? []; }
  get pointsCriteres(): number { return this.criteres.reduce((t, c) => t + c.points, 0); }
  get nbAmeliorables(): number { return this.criteres.filter(c => c.points < c.pointsMax).length; }

  pourcent(points: number, max: number): number {
    return max > 0 ? Math.min(100, Math.round(points / max * 100)) : 0;
  }

  niveauAtteint(min: number): boolean { return this.score >= min; }
}
