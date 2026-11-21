import { DatePipe } from '@angular/common';
import { Component, HostListener, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Evaluation } from '../../models/evaluation';
import { estPassee, estTerminee, Reservation, StatutAffiche, statutAffiche } from '../../models/reservation';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';
import { EvaluationService } from '../../services/evaluation.service';
import { ReservationService } from '../../services/reservation.service';
import { Etoiles } from '../../shared/etoiles';
import { StatutReservationTag } from '../../shared/statut-reservation';

type Onglet = 'avenir' | 'passees';
type Filtre = 'TOUS' | StatutAffiche;

@Component({
  selector: 'app-mes-reservations',
  imports: [DatePipe, FormsModule, RouterLink, Etoiles, StatutReservationTag],
  templateUrl: './mes-reservations.html',
  styleUrl: './mes-reservations.css',
})
export class MesReservations implements OnInit {
  private reservationService = inject(ReservationService);
  private evaluationService = inject(EvaluationService);
  private auth = inject(AuthService);

  reservations: Reservation[] = [];
  // avis déjà donnés, par id de réservation (null = pas encore évaluée)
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
  notification = '';

  // annulation (US-17)
  aAnnuler?: Reservation;
  erreurAnnulation = '';
  annulationEnCours = false;

  // évaluation (US-16)
  aEvaluer?: Reservation;
  note = 0;
  commentaire = '';
  erreurEvaluation = '';
  evaluationEnCours = false;
  readonly maxCommentaire = 500;

  ngOnInit(): void {
    const clientId = this.auth.session()?.id;
    if (!clientId) {
      this.chargement = false;
      return;
    }
    this.reservationService.listerParClient(clientId).subscribe({
      next: (liste) => {
        this.reservations = liste;
        this.chargement = false;
        this.chargerEvaluations();
      },
      error: (err) => {
        this.erreur = messageErreur(err, "Impossible de charger vos réservations.");
        this.chargement = false;
      }
    });
  }

  // Pour chaque prestation terminée, on demande au back si l'avis existe déjà :
  // le formulaire n'est proposé qu'une seule fois par réservation.
  private chargerEvaluations(): void {
    const terminees = this.reservations.filter(estTerminee);
    if (terminees.length === 0) {
      return;
    }
    forkJoin(terminees.map(r => this.evaluationService.deLaReservation(r.id))).subscribe(avis => {
      terminees.forEach((r, i) => this.evaluations.set(r.id, avis[i]));
    });
  }

  get avenir(): Reservation[] {
    return this.reservations.filter(r => !estPassee(r));
  }

  get passees(): Reservation[] {
    return this.reservations.filter(estPassee);
  }

  get affichees(): Reservation[] {
    const liste = this.onglet === 'avenir' ? this.avenir : this.passees;
    return this.filtre === 'TOUS' ? liste : liste.filter(r => statutAffiche(r) === this.filtre);
  }

  choisirOnglet(o: Onglet): void {
    this.onglet = o;
    this.filtre = 'TOUS';
  }

  avis(r: Reservation): Evaluation | null | undefined {
    return this.evaluations.get(r.id);
  }

  // on peut annuler tant que la prestation n'a pas commencé ; le back applique la règle des 12 h
  peutAnnuler(r: Reservation): boolean {
    return (r.statut === 'EN_ATTENTE' || r.statut === 'CONFIRMEE') && new Date(r.dateDebut).getTime() > Date.now();
  }

  peutEvaluer(r: Reservation): boolean {
    return estTerminee(r) && this.avis(r) === null;
  }

  duree(r: Reservation): string {
    const h = (new Date(r.dateFin).getTime() - new Date(r.dateDebut).getTime()) / 3600000;
    return Math.round(h * 10) / 10 + ' h';
  }

  // ----- annulation -----
  ouvrirAnnulation(r: Reservation): void {
    this.aAnnuler = r;
    this.erreurAnnulation = '';
  }

  confirmerAnnulation(): void {
    const r = this.aAnnuler;
    const clientId = this.auth.session()?.id;
    if (!r || !clientId) {
      return;
    }
    this.annulationEnCours = true;
    this.erreurAnnulation = '';
    this.reservationService.annulerParClient(r.id, clientId).subscribe({
      next: (maj) => {
        r.statut = maj.statut;
        this.annulationEnCours = false;
        this.aAnnuler = undefined;
        this.notifier('Réservation annulée', 'Le prestataire a été prévenu par email.');
      },
      // ex. « Annulation impossible : la réservation est confirmée et commence dans moins de 12 heures »
      error: (err) => {
        this.erreurAnnulation = messageErreur(err, "La réservation n'a pas pu être annulée.");
        this.annulationEnCours = false;
      }
    });
  }

  // ----- évaluation -----
  ouvrirEvaluation(r: Reservation): void {
    this.aEvaluer = r;
    this.note = 0;
    this.commentaire = '';
    this.erreurEvaluation = '';
  }

  envoyerEvaluation(): void {
    const r = this.aEvaluer;
    const clientId = this.auth.session()?.id;
    if (!r || !clientId) {
      return;
    }
    if (this.note < 1) {
      this.erreurEvaluation = 'Veuillez choisir une note.';
      return;
    }
    this.evaluationEnCours = true;
    this.erreurEvaluation = '';
    this.evaluationService.evaluer(r.id, clientId, { note: this.note, commentaire: this.commentaire.trim() }).subscribe({
      next: (e) => {
        this.evaluations.set(r.id, e);
        this.evaluationEnCours = false;
        this.aEvaluer = undefined;
        this.notifier('Merci pour votre avis', 'Votre évaluation a bien été envoyée.');
      },
      error: (err) => {
        this.erreurEvaluation = messageErreur(err, "L'évaluation n'a pas pu être envoyée.");
        this.evaluationEnCours = false;
        // « déjà évaluée » : on recharge l'avis pour retirer le bouton
        if (err?.status === 409) {
          this.evaluationService.deLaReservation(r.id).subscribe(e => this.evaluations.set(r.id, e));
        }
      }
    });
  }

  fermer(): void {
    if (!this.annulationEnCours && !this.evaluationEnCours) {
      this.aAnnuler = undefined;
      this.aEvaluer = undefined;
    }
  }

  @HostListener('document:keydown.escape')
  surEchap(): void {
    this.fermer();
  }

  private notifier(titre: string, detail: string): void {
    this.notification = titre + '|' + detail;
    setTimeout(() => this.notification = '', 4500);
  }

  get notifTitre(): string { return this.notification.split('|')[0]; }
  get notifDetail(): string { return this.notification.split('|')[1] ?? ''; }
}
