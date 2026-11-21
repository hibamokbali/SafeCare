import { Component, inject, OnInit } from '@angular/core';
import { photoUrl } from '../../services/photo';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Etoiles } from '../../shared/etoiles';
import { Evaluation } from '../../models/evaluation';
import { EvaluationService } from '../../services/evaluation.service';
import { estApprouve, Prestataire } from '../../models/prestataire';
import { VILLES } from '../../models/villes';
import { AuthService } from '../../services/auth.service';
import { PrestataireService } from '../../services/prestataire.service';

@Component({
  selector: 'app-accueil',
  imports: [FormsModule, RouterLink, Etoiles],
  templateUrl: './accueil.html',
  styleUrl: './accueil.css',
})
export class Accueil implements OnInit {
  private prestataireService = inject(PrestataireService);
  private router = inject(Router);
  private evaluationService = inject(EvaluationService);
  protected auth = inject(AuthService);

  villes = VILLES.map(v => v.nom);
  type: 'babysitter' | 'petsitter' | '' = '';
  ville = '';

  prestataires: Prestataire[] = [];
  avisParents: { avis: Evaluation; prestataire: Prestataire }[] = [];

  ngOnInit(): void {
    this.prestataireService.lister().subscribe({
      next: (liste) => {
        this.prestataires = liste.filter(estApprouve);
        this.chargerAvis();
      },
      error: () => this.prestataires = []
    });
  }

  // Avis de la page d'accueil : les meilleurs commentaires parmi les prestataires les mieux notés.
  // (le back n'a pas d'URL globale : on lit les avis de quelques prestataires)
  private chargerAvis(): void {
    const candidats = this.prestataires
      .filter(p => (p.noteMoyenne ?? 0) >= 4)
      .sort((a, b) => (b.noteMoyenne ?? 0) - (a.noteMoyenne ?? 0))
      .slice(0, 8);
    if (candidats.length === 0) {
      return;
    }
    forkJoin(candidats.map(p => this.evaluationService.duPrestataire(p.id).pipe(catchError(() => of([] as Evaluation[])))))
      .subscribe(listes => {
        const tous = listes.flatMap((avis, i) => avis.map(a => ({ avis: a, prestataire: candidats[i] })));
        this.avisParents = tous
          .filter(x => x.avis.note >= 4 && !!x.avis.commentaire?.trim())
          .sort((a, b) => b.avis.dateEvaluation.localeCompare(a.avis.dateEvaluation))
          .slice(0, 3);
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
