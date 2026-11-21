import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Animal, Enfant } from '../../models/client';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';
import { FicheService } from '../../services/fiche.service';

@Component({
  selector: 'app-fiches',
  imports: [FormsModule],
  templateUrl: './fiches.html',
  styleUrl: './fiches.css',
})
export class Fiches implements OnInit {
  private fiches = inject(FicheService);
  private auth = inject(AuthService);

  private clientId = 0;
  enfants: Enfant[] = [];
  animaux: Animal[] = [];
  chargement = true;

  enfant: Enfant = this.enfantVierge();
  animal: Animal = this.animalVierge();
  erreurEnfant = '';
  erreurAnimal = '';

  ngOnInit(): void {
    this.clientId = this.auth.session()?.id ?? 0;
    this.chargerEnfants();
    this.chargerAnimaux();
  }

  chargerEnfants(): void {
    this.fiches.listerEnfants(this.clientId).subscribe({
      next: (l) => { this.enfants = l; this.chargement = false; },
      error: () => { this.erreurEnfant = 'Impossible de charger les fiches enfants.'; this.chargement = false; }
    });
  }

  enregistrerEnfant(): void {
    this.erreurEnfant = '';
    if (!this.enfant.prenom.trim()) {
      this.erreurEnfant = 'Le prénom est obligatoire.';
      return;
    }
    const e: Enfant = { ...this.enfant, prenom: this.enfant.prenom.trim(), age: Number(this.enfant.age) || 0 };
    if (e.age < 0) {
      this.erreurEnfant = "L'âge ne peut pas être négatif.";
      return;
    }
    const appel = e.id ? this.fiches.modifierEnfant(e) : this.fiches.ajouterEnfant(this.clientId, e);
    appel.subscribe({
      next: () => { this.enfant = this.enfantVierge(); this.chargerEnfants(); },
      error: (err) => this.erreurEnfant = messageErreur(err, "L'enregistrement a échoué.")
    });
  }

  modifierEnfant(e: Enfant): void {
    this.enfant = { ...e, besoinsParticuliers: e.besoinsParticuliers ?? '' };
    this.erreurEnfant = '';
  }

  annulerEnfant(): void {
    this.enfant = this.enfantVierge();
    this.erreurEnfant = '';
  }

  supprimerEnfant(e: Enfant): void {
    if (!confirm(`Supprimer la fiche de ${e.prenom} ?`)) {
      return;
    }
    this.fiches.supprimerEnfant(e.id!).subscribe({
      next: () => { if (this.enfant.id === e.id) { this.annulerEnfant(); } this.chargerEnfants(); },
      error: (err) => this.erreurEnfant = messageErreur(err, 'La suppression a échoué.')
    });
  }

  chargerAnimaux(): void {
    this.fiches.listerAnimaux(this.clientId).subscribe({
      next: (l) => this.animaux = l,
      error: () => this.erreurAnimal = 'Impossible de charger les fiches animaux.'
    });
  }

  enregistrerAnimal(): void {
    this.erreurAnimal = '';
    if (!this.animal.nom.trim() || !this.animal.espece.trim()) {
      this.erreurAnimal = "Le nom et l'espèce sont obligatoires.";
      return;
    }
    const a: Animal = {
      ...this.animal, nom: this.animal.nom.trim(), espece: this.animal.espece.trim(),
      age: Number(this.animal.age) || 0
    };
    if (a.age < 0) {
      this.erreurAnimal = "L'âge ne peut pas être négatif.";
      return;
    }
    const appel = a.id ? this.fiches.modifierAnimal(a) : this.fiches.ajouterAnimal(this.clientId, a);
    appel.subscribe({
      next: () => { this.animal = this.animalVierge(); this.chargerAnimaux(); },
      error: (err) => this.erreurAnimal = messageErreur(err, "L'enregistrement a échoué.")
    });
  }

  modifierAnimal(a: Animal): void {
    this.animal = { ...a, besoinsParticuliers: a.besoinsParticuliers ?? '' };
    this.erreurAnimal = '';
  }

  annulerAnimal(): void {
    this.animal = this.animalVierge();
    this.erreurAnimal = '';
  }

  supprimerAnimal(a: Animal): void {
    if (!confirm(`Supprimer la fiche de ${a.nom} ?`)) {
      return;
    }
    this.fiches.supprimerAnimal(a.id!).subscribe({
      next: () => { if (this.animal.id === a.id) { this.annulerAnimal(); } this.chargerAnimaux(); },
      error: (err) => this.erreurAnimal = messageErreur(err, 'La suppression a échoué.')
    });
  }

  private enfantVierge(): Enfant { return { prenom: '', age: 0, besoinsParticuliers: '' }; }
  private animalVierge(): Animal { return { nom: '', espece: '', age: 0, besoinsParticuliers: '' }; }
}
