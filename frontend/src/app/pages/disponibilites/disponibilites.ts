import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Disponibilite, JOURS, JourSemaine } from '../../models/prestataire';
import { DisponibiliteService, heureCourte } from '../../services/disponibilite.service';
import { messageErreur } from '../../services/erreur';

@Component({
  selector: 'app-disponibilites',
  imports: [FormsModule],
  templateUrl: './disponibilites.html',
  styleUrl: './disponibilites.css',
})
export class Disponibilites implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(DisponibiliteService);

  private prestataireId = 0;
  jours = JOURS;
  heure = heureCourte;

  dispos: Disponibilite[] = [];
  chargement = true;
  erreur = '';

  jour: JourSemaine = 'MONDAY';
  debut = '08:00';
  fin = '12:00';
  enCours = false;

  ngOnInit(): void {
    this.prestataireId = Number(this.route.snapshot.paramMap.get('id'));
    this.service.lister(this.prestataireId).subscribe({
      next: (d) => { this.dispos = d; this.chargement = false; },
      error: () => { this.erreur = 'Impossible de charger les disponibilités.'; this.chargement = false; }
    });
  }

  parJour(jour: JourSemaine): Disponibilite[] {
    return this.dispos
      .filter(d => d.jour === jour)
      .sort((a, b) => a.heureDebut.localeCompare(b.heureDebut));
  }

  ajouter(): void {
    this.erreur = '';
    if (!this.debut || !this.fin) {
      this.erreur = 'Indiquez une heure de début et une heure de fin.';
      return;
    }
    if (this.fin <= this.debut) {
      this.erreur = "L'heure de fin doit être après l'heure de début.";
      return;
    }
    // Créneau invalide ou déjà existant → refusé (voir diagramme de séquence)
    const chevauche = this.dispos.some(d =>
      d.jour === this.jour && this.debut < heureCourte(d.heureFin) && this.fin > heureCourte(d.heureDebut));
    if (chevauche) {
      this.erreur = 'Ce créneau existe déjà ou chevauche un créneau de ce jour.';
      return;
    }

    this.enCours = true;
    this.service.ajouter(this.prestataireId, { jour: this.jour, heureDebut: this.debut, heureFin: this.fin }).subscribe({
      next: (d) => {
        this.dispos = [...this.dispos, d];
        this.enCours = false;
      },
      error: (err) => {
        this.erreur = messageErreur(err, "Le créneau n'a pas pu être enregistré.");
        this.enCours = false;
      }
    });
  }

  supprimer(d: Disponibilite): void {
    this.service.supprimer(d.id!).subscribe({
      next: () => this.dispos = this.dispos.filter(x => x.id !== d.id),
      error: (err) => this.erreur = messageErreur(err, 'La suppression a échoué.')
    });
  }
}
