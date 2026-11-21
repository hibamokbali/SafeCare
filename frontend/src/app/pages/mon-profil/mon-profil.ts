import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { forkJoin, Observable, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { Prestataire } from '../../models/prestataire';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';
import { CarteLocalisation } from '../../shared/carte-localisation';
import { FormPrestataire, SoumissionPrestataire } from '../../shared/form-prestataire';
import { StatutCompteTag } from '../../shared/statut-compte';
import { ouvrirDocument } from '../../services/documents';

@Component({
  selector: 'app-mon-profil',
  imports: [DatePipe, CarteLocalisation, FormPrestataire, StatutCompteTag],
  templateUrl: './mon-profil.html',
  styleUrl: './mon-profil.css',
})
export class MonProfil implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(PrestataireService);

  prestataire?: Prestataire;
  erreur = '';
  edition = false;
  enCours = false;

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.service.trouver(id).subscribe({
      next: (p) => {
        this.prestataire = p;
        this.edition = !this.profilComplet;
      },
      error: () => this.erreur = 'Impossible de charger votre profil.'
    });
  }

  // juste après l'inscription : ville et tarif ne sont pas encore renseignés
  get profilComplet(): boolean {
    return !!this.prestataire?.ville && (this.prestataire?.tarifHoraire ?? 0) > 0;
  }

  enregistrer(s: SoumissionPrestataire): void {
    this.erreur = '';
    this.enCours = true;
    this.service.modifier(s.prestataire).pipe(
      switchMap(p => s.photo ? this.service.televerserPhoto(p.id, s.photo) : of(p))
    ).subscribe({
      next: (p) => {
        this.prestataire = p;
        this.edition = false;
        this.enCours = false;
      },
      error: (err) => {
        this.erreur = messageErreur(err, 'La modification a échoué.');
        this.enCours = false;
      }
    });
  }

  ajouterDocuments(event: Event): void {
    const champ = event.target as HTMLInputElement;
    const fichiers = Array.from(champ.files ?? []);
    if (!fichiers.length || !this.prestataire) {
      return;
    }
    const id = this.prestataire.id;
    const envois: Observable<unknown>[] = fichiers.map(f => this.service.televerserDocument(id, f));

    forkJoin(envois).subscribe({
      next: () => { champ.value = ''; this.charger(); },
      error: (err) => this.erreur = messageErreur(err, "Les documents n'ont pas pu être enregistrés.")
    });
  }
    ouvrir(documentId: number | undefined, nom: string): void {
    if (documentId !== undefined) {
      ouvrirDocument(this.service.telechargerDocument(documentId), nom, (m) => this.erreur = m);
    }
  }
  supprimerDocument(documentId: number | undefined): void {
    if (documentId === undefined || !confirm('Supprimer ce document ?')) {
      return;
    }
    this.service.supprimerDocument(documentId).subscribe({
      next: () => this.charger(),
      error: (err) => this.erreur = messageErreur(err, 'La suppression a échoué.')
    });
  }
}
