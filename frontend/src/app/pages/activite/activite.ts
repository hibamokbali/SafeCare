import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Evaluation } from '../../models/evaluation';
import { Prestataire } from '../../models/prestataire';
import { estPassee, estTerminee, Reservation, StatutAffiche, statutAffiche } from '../../models/reservation';
import { messageErreur } from '../../services/erreur';
import { EvaluationService } from '../../services/evaluation.service';
import { PrestataireService } from '../../services/prestataire.service';
import { ReservationService } from '../../services/reservation.service';
import { BadgeNiveau } from '../../shared/badge';
import { Etoiles } from '../../shared/etoiles';
import { StatutReservationTag } from '../../shared/statut-reservation';

type Onglet = 'avenir' | 'passees';
type Filtre = 'TOUS' | StatutAffiche;

// US-19 : historique des prestations du prestataire, passées et à venir
@Component({
  selector: 'app-activite',
  imports: [DatePipe, DecimalPipe, RouterLink, Etoiles, BadgeNiveau, StatutReservationTag],
  templateUrl: './activite.html',
})
export class Activite implements OnInit {
  private route = inject(ActivatedRoute);
  private reservationService = inject(ReservationService);
  private evaluationService = inject(EvaluationService);
  private prestataireService = inject(PrestataireService);

  prestataire?: Prestataire;
  reservations: Reservation[] = [];
  evaluations = new Map<number, Evaluation | null>();

  onglet: Onglet = 'avenir';
  filtre: Filtre = 'TOUS';
  filtres: { valeur: Filtre; libelle: string }[] = [
    { valeur: 'TOUS', libelle: 'Tous' },
    { valeur: 'EN_ATTENTE', libelle: 'En attente' },
    { valeur: 'CONFIRMEE', libelle: 'Confirmée' },
    { valeur: 'TERMINEE', libelle: 'Terminée' },
    { valeur: 'ANNULEE', libelle: 'Annulée' }
  ];

  chargement = true;
  erreur = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.prestataireService.score(id).subscribe({ next: (p) => this.prestataire = p });

    this.reservationService.listerParPrestataire(id).subscribe({
      next: (liste) => {
        this.reservations = liste;
        this.chargement = false;
        const terminees = liste.filter(estTerminee);
        if (terminees.length > 0) {
          forkJoin(terminees.map(r => this.evaluationService.deLaReservation(r.id))).subscribe(avis =>
            terminees.forEach((r, i) => this.evaluations.set(r.id, avis[i])));
        }
      },
      error: (err) => {
        this.erreur = messageErreur(err, "Impossible de charger l'historique.");
        this.chargement = false;
      }
    });
  }

  get avenir(): Reservation[] { return this.reservations.filter(r => !estPassee(r)); }
  get passees(): Reservation[] { return this.reservations.filter(estPassee); }

  get affichees(): Reservation[] {
    const liste = this.onglet === 'avenir' ? this.avenir : this.passees;
    return this.filtre === 'TOUS' ? liste : liste.filter(r => statutAffiche(r) === this.filtre);
  }

  choisirOnglet(o: Onglet): void {
    this.onglet = o;
    this.filtre = 'TOUS';
  }

  private duMois(r: Reservation): boolean {
    const d = new Date(r.dateDebut);
    const n = new Date();
    return d.getMonth() === n.getMonth() && d.getFullYear() === n.getFullYear();
  }

  // réservations du mois qui ne sont pas annulées
  get nbCeMois(): number {
    return this.reservations.filter(r => this.duMois(r) && r.statut !== 'ANNULEE').length;
  }

  // gains du mois = prestations terminées ce mois-ci
  get gainsCeMois(): number {
    return this.reservations.filter(r => this.duMois(r) && estTerminee(r)).reduce((t, r) => t + r.montant, 0);
  }

  avis(r: Reservation): Evaluation | null | undefined {
    return this.evaluations.get(r.id);
  }
}
