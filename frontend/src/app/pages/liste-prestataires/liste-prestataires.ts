import { Component, inject, OnInit } from '@angular/core';
import { photoUrl } from '../../services/photo';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { estApprouve, Prestataire } from '../../models/prestataire';
import { DecimalPipe } from '@angular/common';
import { BadgeNiveau } from '../../shared/badge';

@Component({
  selector: 'app-liste-prestataires',
  imports: [RouterLink, FormsModule, DecimalPipe, BadgeNiveau],
  templateUrl: './liste-prestataires.html',
  styleUrl: './liste-prestataires.css',
})
export class ListePrestataires implements OnInit {
  private prestataireService = inject(PrestataireService);
  private route = inject(ActivatedRoute);

  tous: Prestataire[] = [];
  chargement = true;
  erreur = false;

  babysitter = true;
  petsitter = true;
  ville = '';
  tarifMax: number | null = null;

  ngOnInit(): void {
    // recherche depuis l'accueil : ?type=...&ville=...
    const q = this.route.snapshot.queryParamMap;
    if (q.get('type') === 'babysitter') { this.petsitter = false; }
    if (q.get('type') === 'petsitter') { this.babysitter = false; }
    this.ville = q.get('ville') ?? '';
    this.prestataireService.lister().subscribe({
      next: (data) => {
        this.tous = data.filter(estApprouve);
        this.chargement = false;
      },
      error: () => {
        this.erreur = true;
        this.chargement = false;
      }
    });
  }

  get villes(): string[] {
    return [...new Set(this.tous.map(p => p.ville))].sort((a, b) => a.localeCompare(b, 'fr'));
  }

  get visibles(): Prestataire[] {
    return this.tous.filter(p =>
      ((p.type === 'BABYSITTING' && this.babysitter) || (p.type === 'PETSITTING' && this.petsitter))
      && (!this.ville || p.ville.toLowerCase() === this.ville.toLowerCase())
      && (this.tarifMax === null || p.tarifHoraire <= this.tarifMax));
  }

  get filtresActifs(): boolean {
    return !this.babysitter || !this.petsitter || !!this.ville || this.tarifMax !== null;
  }

  reinitialiser(): void {
    this.babysitter = true;
    this.petsitter = true;
    this.ville = '';
    this.tarifMax = null;
  }

  photoDe(p: Prestataire): string {
    return photoUrl(p);
  }
}
