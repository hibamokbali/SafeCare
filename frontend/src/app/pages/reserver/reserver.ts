import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { ReservationService } from '../../services/reservation.service';
import { Prestataire } from '../../models/prestataire';
import { Reservation } from '../../models/reservation';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reserver',
  imports: [FormsModule, RouterLink],
  templateUrl: './reserver.html',
  styleUrl: './reserver.css',
})
export class Reserver  implements OnInit{
  private route = inject(ActivatedRoute);
  private prestataireService = inject(PrestataireService);
  private reservationService = inject(ReservationService);

  prestataire?: Prestataire;
  erreurChargement = false;

  // Champs du formulaire
  prenom = '';
  nom = '';
  telephone = '';
  email = '';
  date = '';
  heureDebut = '';
  heureFin = '';
  adresse = '';
  instructions = '';

  // Aperçu du récapitulatif
  duree = 0;
  montant = 0;
  aujourdhui = new Date().toISOString().slice(0, 10);

  envoiEnCours = false;
  erreur = '';
  reservationCreee?: Reservation;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.prestataireService.trouver(id).subscribe({
      next: (p) => this.prestataire = p,
      error: () => this.erreurChargement = true
    });
  }

 // substring(0, 2) prend les heures   : "14:30" → "14"
  // substring(3, 5) prend les minutes  : "14:30" → "30"
  // Number() transforme le texte en nombre, puis : heures × 60 + minutes
  // Exemple : "14:30" → 14 × 60 + 30 = 870 minutes
  enMinutes(heure: string): number {
    return Number(heure.substring(0, 2)) * 60 + Number(heure.substring(3, 5));
  }
// Exemple : 14:00 → 17:00  =  1020 − 840 = 180 minutes = 3 h
  // Montant (aperçu) = durée × tarif horaire  →  3 h × 15 DT = 45 DT
  calculer(): void {
    const minutes = this.enMinutes(this.heureFin) - this.enMinutes(this.heureDebut);
    this.duree = minutes > 0 ? minutes / 60 : 0;
    this.montant = this.duree * (this.prestataire?.tarifHoraire ?? 0);
  }

  envoyer(): void {
    this.erreur = '';
    this.envoiEnCours = true;

    this.reservationService.creer(this.prestataire!.id, {
      visiteur: { prenom: this.prenom, nom: this.nom, email: this.email, telephone: this.telephone },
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
        this.erreur = err.error?.message || "La demande n'a pas pu être envoyée.";
        this.envoiEnCours = false;
      }
    });
  }
  
  
 

}
