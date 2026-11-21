import { Routes } from '@angular/router';
import { roleGuard } from './auth.guard';
import { LayoutVisiteur } from './layouts/layout-visiteur/layout-visiteur';
import { LayoutPrestataire } from './layouts/layout-prestataire/layout-prestataire';
import { LayoutAdmin } from './layouts/layout-admin/layout-admin';
import { ListePrestataires } from './pages/liste-prestataires/liste-prestataires';
import { ProfilPrestataire } from './pages/profil-prestataire/profil-prestataire';
import { Reserver } from './pages/reserver/reserver';
import { Messagerie } from './pages/messagerie/messagerie';
import { Connexion } from './pages/connexion/connexion';
import { Inscription } from './pages/inscription/inscription';
import { Fiches } from './pages/fiches/fiches';
import { Demandes } from './pages/demandes/demandes';
import { Disponibilites } from './pages/disponibilites/disponibilites';
import { MonProfil } from './pages/mon-profil/mon-profil';
import { AdminPrestataires } from './pages/admin-prestataires/admin-prestataires';
import { AdminCompte } from './pages/admin-compte/admin-compte';
import { Accueil } from './pages/accueil/accueil';
import { MesReservations } from './pages/mes-reservations/mes-reservations';
import { Activite } from './pages/activite/activite';
import { MonBadge } from './pages/mon-badge/mon-badge';
import { AdminSanction } from './pages/admin-sanction/admin-sanction';
import { AdminStatistiques } from './pages/admin-statistiques/admin-statistiques';

export const routes: Routes = [
  // Cadre visiteur / client
  {
    path: '', component: LayoutVisiteur,
    children: [
      { path: '', component: Accueil, pathMatch: 'full' },
      { path: 'prestataires', component: ListePrestataires },
      { path: 'prestataires/:idPrestataire', component: ProfilPrestataire },
      { path: 'reserver/:idPrestataire', component: Reserver },
      { path: 'messagerie', component: Messagerie },
      { path: 'messagerie/:idPrestataire', component: Messagerie },
      { path: 'connexion', component: Connexion },
      { path: 'inscription', component: Inscription },
      { path: 'inscription/client', redirectTo: 'inscription' },
      { path: 'inscription/prestataire', redirectTo: () => '/inscription?type=prestataire' },
      { path: 'client/fiches', component: Fiches, canActivate: [roleGuard('CLIENT')] },
      { path: 'client/reservations', component: MesReservations, canActivate: [roleGuard('CLIENT')] }
    ]
  },
  // Cadre prestataire (connexion obligatoire)
  {
    path: 'prestataire/:id', component: LayoutPrestataire, canActivate: [roleGuard('PRESTATAIRE')],
    children: [
      { path: '', redirectTo: 'demandes', pathMatch: 'full' },
      { path: 'demandes', component: Demandes },
      { path: 'activite', component: Activite },
      { path: 'badge', component: MonBadge },
      { path: 'disponibilites', component: Disponibilites },
      { path: 'messagerie', component: Messagerie },
      { path: 'profil', component: MonProfil }
    ]
  },
  // Cadre administrateur (connexion obligatoire)
  {
    path: 'admin', component: LayoutAdmin, canActivate: [roleGuard('ADMIN')],
    children: [
      { path: '', redirectTo: 'prestataires', pathMatch: 'full' },
      { path: 'prestataires', component: AdminPrestataires },
      { path: 'prestataires/:idPrestataire', component: AdminCompte },
      { path: 'prestataires/:idPrestataire/sanction', component: AdminSanction },
      { path: 'statistiques', component: AdminStatistiques }
    ]
  },
  // Toute autre adresse → page d'accueil
  { path: '**', redirectTo: '' }
];
