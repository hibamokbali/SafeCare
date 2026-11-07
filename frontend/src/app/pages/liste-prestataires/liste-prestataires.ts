import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PrestataireService } from '../../services/prestataire.service';
import { Prestataire } from '../../models/prestataire';

@Component({
  selector: 'app-liste-prestataires',
  imports: [RouterLink],
  templateUrl: './liste-prestataires.html',
  styleUrl: './liste-prestataires.css',
})
export class ListePrestataires implements OnInit {
  private prestataireService = inject(PrestataireService);

  prestataires: Prestataire[] = [];
  chargement = true;
  erreur = false;

  ngOnInit(): void {
    this.prestataireService.lister().subscribe({
      next: (data) => {
        this.prestataires = data;
        this.chargement = false;
      },
      error: () => {
        this.erreur = true;
        this.chargement = false;
      }
    });
  }


}
