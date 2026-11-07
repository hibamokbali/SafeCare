import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { ReservationService } from '../../services/reservation.service';
import { Prestataire } from '../../models/prestataire';
import { Reservation } from '../../models/reservation';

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

  prestataire?: Prestataire;
  demandes: Reservation[] = [];
  chargement = true;
  erreur = '';

  ngOnInit(): void {
    // L'id du prestataire vient de l'URL : /prestataire/2/demandes
    const id = Number(this.route.snapshot.paramMap.get('id'));

    // Pour afficher son nom dans le titre
    this.prestataireService.trouver(id).subscribe({
      next: (p) => this.prestataire = p
    });

    // Les demandes reçues par ce prestataire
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

  // Le back passe le statut à CONFIRMEE et envoie l'email au visiteur
  confirmer(r: Reservation): void {
    this.reservationService.confirmer(r.id).subscribe({
      next: (maj) => r.statut = maj.statut,
      error: (err) => this.erreur = err.error?.message || "La demande n'a pas pu être confirmée."
    });
  }

  // Le back passe le statut à ANNULEE et envoie l'email au visiteur
  annuler(r: Reservation): void {
    this.reservationService.annuler(r.id).subscribe({
      next: (maj) => r.statut = maj.statut,
      error: (err) => this.erreur = err.error?.message || "La demande n'a pas pu être annulée."
    });
  }}