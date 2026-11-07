import { Routes } from '@angular/router';
import { LayoutVisiteur } from './layouts/layout-visiteur/layout-visiteur';
import { ListePrestataires } from './pages/liste-prestataires/liste-prestataires';
import { Reserver } from './pages/reserver/reserver';
import { Messagerie } from './pages/messagerie/messagerie';
import { LayoutPrestataire } from './layouts/layout-prestataire/layout-prestataire';
import { Demandes } from './pages/demandes/demandes';

export const routes: Routes = [
    // Cadre visiteur
  {
    path: '', component: LayoutVisiteur,
    children: [
      { path: '', redirectTo: 'prestataires', pathMatch: 'full' },
      { path: 'prestataires', component: ListePrestataires },
      { path: 'reserver/:idPrestataire', component: Reserver },
      { path: 'messagerie/:idPrestataire', component: Messagerie }
    ]
  },
  // Cadre prestataire
  {
    path: 'prestataire/:id', component: LayoutPrestataire,
    children: [
      { path: '', redirectTo: 'demandes', pathMatch: 'full' },
      { path: 'demandes', component: Demandes },
      { path: 'messagerie', component: Messagerie }
    ]
  },
  // Toute autre adresse → liste des prestataires
  { path: '**', redirectTo: 'prestataires' }
];
