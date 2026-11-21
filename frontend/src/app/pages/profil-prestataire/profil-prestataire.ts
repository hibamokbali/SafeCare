import { Component, inject, OnInit } from '@angular/core';
import { photoUrl } from '../../services/photo';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Disponibilite, estApprouve, JOURS, JourSemaine, Prestataire } from '../../models/prestataire';
import { AuthService } from '../../services/auth.service';
import { heureCourte } from '../../services/disponibilite.service';
import { PrestataireService } from '../../services/prestataire.service';
import { CarteLocalisation } from '../../shared/carte-localisation';
import { BadgeNiveau } from '../../shared/badge';
import { Etoiles } from '../../shared/etoiles';
import { Evaluation } from '../../models/evaluation';
import { EvaluationService } from '../../services/evaluation.service';

@Component({
  selector: 'app-profil-prestataire',
  imports: [RouterLink, DatePipe, DecimalPipe, CarteLocalisation, BadgeNiveau, Etoiles],
  templateUrl: './profil-prestataire.html',
  styleUrl: './profil-prestataire.css',
})
export class ProfilPrestataire implements OnInit {
  private route = inject(ActivatedRoute);
  private prestataireService = inject(PrestataireService);
  private auth = inject(AuthService);
  private evaluationService = inject(EvaluationService);

  prestataire?: Prestataire;
  avis: Evaluation[] = [];
  avisCharges = false;
  erreurChargement = false;
  jours = JOURS;
  heure = heureCourte;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('idPrestataire'));
    this.prestataireService.trouver(id).subscribe({
      next: (p) => this.prestataire = p,
      error: () => this.erreurChargement = true
    });
    // US-16 : avis des parents (les plus récents d'abord)
    this.evaluationService.duPrestataire(id).subscribe({
      next: (liste) => { this.avis = liste; this.avisCharges = true; },
      error: () => this.avisCharges = true
    });
  }

  // Un profil non approuvé n'est pas public (sauf pour l'administrateur)
  get consultable(): boolean {
    return !!this.prestataire && (estApprouve(this.prestataire) || this.auth.role() === 'ADMIN');
  }

  creneaux(jour: JourSemaine): Disponibilite[] {
    return (this.prestataire?.disponibilites ?? [])
      .filter(d => d.jour === jour)
      .sort((a, b) => a.heureDebut.localeCompare(b.heureDebut));
  }

  get aDesDisponibilites(): boolean {
    return (this.prestataire?.disponibilites?.length ?? 0) > 0;
  }

  photoDe(p: Prestataire): string {
    return photoUrl(p);
  }
}
