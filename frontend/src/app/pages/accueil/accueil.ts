import { Component, inject, OnInit } from '@angular/core';
import { photoUrl } from '../../services/photo';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { estApprouve, Prestataire } from '../../models/prestataire';
import { VILLES } from '../../models/villes';
import { AuthService } from '../../services/auth.service';
import { PrestataireService } from '../../services/prestataire.service';

@Component({
  selector: 'app-accueil',
  imports: [FormsModule, RouterLink],
  templateUrl: './accueil.html',
  styleUrl: './accueil.css',
})
export class Accueil implements OnInit {
  private prestataireService = inject(PrestataireService);
  private router = inject(Router);
  protected auth = inject(AuthService);

  villes = VILLES.map(v => v.nom);
  type: 'babysitter' | 'petsitter' | '' = '';
  ville = '';

  prestataires: Prestataire[] = [];

  ngOnInit(): void {
    this.prestataireService.lister().subscribe({
      next: (liste) => this.prestataires = liste.filter(estApprouve),
      error: () => this.prestataires = []
    });
  }

  get nbVilles(): number {
    return new Set(this.prestataires.map(p => p.ville.toLowerCase())).size;
  }

  get nbBaby(): number {
    return this.prestataires.filter(p => p.type === 'BABYSITTING').length;
  }

  get nbPet(): number {
    return this.prestataires.filter(p => p.type === 'PETSITTING').length;
  }

  get aLaUne(): Prestataire[] {
    return this.prestataires.slice(0, 3);
  }

  photoDe(p: Prestataire): string {
    return photoUrl(p);
  }

  photoManquante(event: Event): void {
    (event.target as HTMLImageElement).style.display = 'none';
  }

  rechercher(): void {
    const queryParams: Record<string, string> = {};
    if (this.type) queryParams['type'] = this.type;
    if (this.ville.trim()) queryParams['ville'] = this.ville.trim();
    this.router.navigate(['/prestataires'], { queryParams });
  }
}
