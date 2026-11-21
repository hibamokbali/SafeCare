import { DecimalPipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BADGES } from '../../models/badge';
import { Statistiques } from '../../models/statistiques';
import { AdminService } from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';
import { BadgeNiveau } from '../../shared/badge';
import { Etoiles } from '../../shared/etoiles';

// US-21 : tableau de bord des statistiques
@Component({
  selector: 'app-admin-statistiques',
  imports: [DecimalPipe, RouterLink, BadgeNiveau, Etoiles],
  templateUrl: './admin-statistiques.html',
  styleUrl: './admin-statistiques.css',
})
export class AdminStatistiques implements OnInit {
  private admin = inject(AdminService);
  private auth = inject(AuthService);

  stats?: Statistiques;
  erreur = '';
  badges = BADGES;

  ngOnInit(): void {
    this.admin.statistiques(this.auth.session()!.id!).subscribe({
      next: (s) => this.stats = s,
      error: (err) => this.erreur = messageErreur(err, 'Impossible de charger les statistiques.')
    });
  }

  get statutsReservation(): { libelle: string; nombre: number; classe: string }[] {
    const s = this.stats;
    return s ? [
      { libelle: 'En attente', nombre: s.reservationsEnAttente, classe: 'attente' },
      { libelle: 'Confirmées', nombre: s.reservationsConfirmees, classe: 'confirme' },
      { libelle: 'Annulées', nombre: s.reservationsAnnulees, classe: 'annule' }
    ] : [];
  }

  get totalBadges(): number {
    return Object.values(this.stats?.prestatairesParBadge ?? {}).reduce((t, n) => t + n, 0);
  }

  part(nombre: number, total: number): number {
    return total > 0 ? Math.round(nombre / total * 100) : 0;
  }
}
