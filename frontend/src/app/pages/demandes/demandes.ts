import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { ReservationService } from '../../services/reservation.service';
import { Prestataire } from '../../models/prestataire';
import { Reservation } from '../../models/reservation';
import { messageErreur } from '../../services/erreur';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-demandes',
  imports: [DatePipe],
  templateUrl: './demandes.html',
  styleUrl: './demandes.css',
})
export class Demandes implements OnInit {
  private route = inject(ActivatedRoute);
  private prestataireService = inject(PrestataireService);
  private reservationService = inject(ReservationService);
  private auth = inject(AuthService);

  prestataire?: Prestataire;
  demandes: Reservation[] = [];
  chargement = true;
  erreur = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.prestataireService.trouver(id).subscribe({
      next: (p) => this.prestataire = p
    });

    this.reservationService.listerParPrestataire(id).subscribe({
      next: (data) => {
        this.demandes = data;
        this.chargement = false;
      },
      error: () => {
        this.erreur = 'Impossible de charger les demandes.';
        this.chargement = false;
      }
    });
  }

  confirmer(r: Reservation): void {
    this.reservationService.confirmer(r.id, this.auth.session()!.id!).subscribe({
      next: (maj) => r.statut = maj.statut,
      error: (err) => this.erreur = messageErreur(err, "La demande n'a pas pu être confirmée.")
    });
  }

  annuler(r: Reservation): void {
    this.reservationService.annuler(r.id, this.auth.session()!.id!).subscribe({
      next: (maj) => r.statut = maj.statut,
      error: (err) => this.erreur = messageErreur(err, "La demande n'a pas pu être annulée.")
    });
  }}