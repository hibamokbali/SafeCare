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
