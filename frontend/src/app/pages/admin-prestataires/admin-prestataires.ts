import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Prestataire, StatutCompte } from '../../models/prestataire';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { AuthService } from '../../services/auth.service';
import { StatutCompteTag } from '../../shared/statut-compte';

type Filtre = 'TOUS' | StatutCompte;

@Component({
  selector: 'app-admin-prestataires',
  imports: [RouterLink, StatutCompteTag],
  templateUrl: './admin-prestataires.html',
})
export class AdminPrestataires implements OnInit {
  private service = inject(PrestataireService);
  private auth = inject(AuthService);

  tous: Prestataire[] = [];
  filtre: Filtre = 'TOUS';
  chargement = true;
  erreur = '';

  ngOnInit(): void {
    this.service.listerPourAdmin(this.auth.session()!.id!).subscribe({
      next: (l) => { this.tous = l; this.chargement = false; },
      error: (err) => { this.erreur = messageErreur(err, 'Impossible de charger les prestataires.'); this.chargement = false; }
    });
  }

  // sans statut (sprint 1) = approuvé
  statutDe(p: Prestataire): StatutCompte {
    return p.statutCompte ?? 'APPROUVE';
  }

  nombre(f: Filtre): number {
    return f === 'TOUS' ? this.tous.length : this.tous.filter(p => this.statutDe(p) === f).length;
  }

  get affiches(): Prestataire[] {
    return this.filtre === 'TOUS' ? this.tous : this.tous.filter(p => this.statutDe(p) === this.filtre);
  }
}
