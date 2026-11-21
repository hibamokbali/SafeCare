import { Prestataire } from './prestataire';
import { Client } from './client';

export type StatutReservation = 'EN_ATTENTE' | 'CONFIRMEE' | 'ANNULEE';

export interface Reservation {
  id: number;
  dateDemande: string;
  dateDebut: string;
  dateFin: string;
  adresse: string;
  instructions?: string;
  montant: number;
  statut: StatutReservation;
  client: Client;
  prestataire: Prestataire;
}

// pas d'id, de montant ni de statut : c'est le back qui les calcule
export interface DemandeReservation {
  client: Client;
  dateDebut: string;
  dateFin: string;
  adresse: string;
  instructions?: string;
}

// « Terminée » n'existe pas côté back : c'est une réservation confirmée dont la date de fin est passée
export type StatutAffiche = StatutReservation | 'TERMINEE';

export function statutAffiche(r: Reservation): StatutAffiche {
  if (r.statut === 'CONFIRMEE' && new Date(r.dateFin).getTime() < Date.now()) {
    return 'TERMINEE';
  }
  return r.statut;
}

export function estTerminee(r: Reservation): boolean {
  return statutAffiche(r) === 'TERMINEE';
}

// À venir = la réservation n'est pas encore finie ; Passées = la date de fin est dépassée
export function estPassee(r: Reservation): boolean {
  return new Date(r.dateFin).getTime() < Date.now();
}
