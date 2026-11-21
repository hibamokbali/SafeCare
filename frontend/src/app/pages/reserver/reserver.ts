import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { creneauCouvert, heureCourte, jourDeLaSemaine } from '../../services/disponibilite.service';
import { messageErreur } from '../../services/erreur';
import { JOURS, Prestataire } from '../../models/prestataire';
import { Reservation } from '../../models/reservation';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reserver',
  imports: [FormsModule, RouterLink],
  templateUrl: './reserver.html',
  styleUrl: './reserver.css',
})
export class Reserver implements OnInit {
  private route = inject(ActivatedRoute);
  private prestataireService = inject(PrestataireService);
  private reservationService = inject(ReservationService);
  auth = inject(AuthService);

  prestataire?: Prestataire;
  erreurChargement = false;

  prenom = '';
  nom = '';
  telephone = '';
  email = '';
  date = '';
  heureDebut = '';
  heureFin = '';
  adresse = '';
  instructions = '';

  duree = 0;
  montant = 0;
  aujourdhui = new Date().toISOString().slice(0, 10);

  envoiEnCours = false;
  erreur = '';
  reservationCreee?: Reservation;

  jours = JOURS;
  heure = heureCourte;

  ngOnInit(): void {
    const s = this.auth.session();
    if (s?.role === 'CLIENT') {
      this.prenom = s.prenom;
      this.nom = s.nom;
      this.email = s.email;
      this.telephone = s.telephone ?? '';
    }

    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.prestataireService.trouver(id).subscribe({
      next: (p) => this.prestataire = p,
      error: () => this.erreurChargement = true
    });
  }

  // "14:30" → 14 × 60 + 30 = 870 minutes
  enMinutes(heure: string): number {
    return Number(heure.substring(0, 2)) * 60 + Number(heure.substring(3, 5));
  }

  // aperçu du montant = durée × tarif horaire
  calculer(): void {
    if (!this.heureDebut || !this.heureFin) {
      this.duree = 0;
      this.montant = 0;
      return;
    }
    const minutes = this.enMinutes(this.heureFin) - this.enMinutes(this.heureDebut);
    this.duree = minutes > 0 ? minutes / 60 : 0;
    this.montant = Math.round(this.duree * (this.prestataire?.tarifHoraire ?? 0) * 100) / 100;
  }

  get aDesDisponibilites(): boolean {
    return (this.prestataire?.disponibilites?.length ?? 0) > 0;
  }

  // T13 : le créneau demandé doit tenir dans une disponibilité du prestataire.
  // Un prestataire qui n'a encore déclaré aucune disponibilité reste réservable.
  get creneauIndisponible(): boolean {
    if (!this.aDesDisponibilites || !this.date || !this.heureDebut || !this.heureFin) {
      return false;
    }
    if (this.heureFin <= this.heureDebut) {
      return false;
    }
    return !creneauCouvert(
      this.prestataire!.disponibilites!, jourDeLaSemaine(this.date), this.heureDebut, this.heureFin);
  }

  envoyer(): void {
    this.erreur = '';
    if (!this.date || !this.heureDebut || !this.heureFin) {
      this.erreur = 'Choisissez la date, l\'heure de début et l\'heure de fin.';
      return;
    }
    if (this.heureFin <= this.heureDebut) {
      this.erreur = "L'heure de fin doit être après l'heure de début.";
      return;
    }
    if (this.creneauIndisponible) {
      this.erreur = "Ce prestataire n'est pas disponible sur ce créneau : choisissez un horaire dans ses disponibilités.";
      return;
    }

    const s = this.auth.session();
    if (s?.role !== 'CLIENT' || !s.id) {
      this.erreur = 'Connectez-vous avec votre compte client pour réserver.';
      return;
    }

    this.envoiEnCours = true;
    this.reservationService.creer(this.prestataire!.id, s.id, {
      client: { prenom: this.prenom, nom: this.nom, email: this.email, telephone: this.telephone },
      dateDebut: this.date + 'T' + this.heureDebut + ':00',
      dateFin: this.date + 'T' + this.heureFin + ':00',
      adresse: this.adresse,
      instructions: this.instructions
    }).subscribe({
      next: (r) => {
        this.reservationCreee = r;
        this.envoiEnCours = false;
      },
      error: (err) => {
        this.erreur = messageErreur(err, "La demande n'a pas pu être envoyée.");
        this.envoiEnCours = false;
      }
    });
  }

  creneaux(jour: string): string {
    return (this.prestataire?.disponibilites ?? [])
      .filter(d => d.jour === jour)
      .sort((a, b) => a.heureDebut.localeCompare(b.heureDebut))
      .map(d => this.heure(d.heureDebut) + ' – ' + this.heure(d.heureFin))
      .join(', ');
  }
}
