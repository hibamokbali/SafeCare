import { Prestataire } from "./prestataire";
import { Visiteur } from "./visiteur";

export type StatutReservation = 'EN_ATTENTE' | 'CONFIRMEE' | 'ANNULEE';

export interface Reservation {
// Ce que Spring renvoie
  id: number;
  dateDemande: string;
  dateDebut: string;      // format "2026-10-24T14:00:00"
  dateFin: string;
  adresse: string;
  instructions?: string;
  montant: number;
  statut: StatutReservation;
  visiteur: Visiteur;
  prestataire: Prestataire;
}

// Ce que le formulaire envoie (pas d'id, de montant ni de statut : c'est le back qui les calcule)
export interface DemandeReservation {
  visiteur: Visiteur;
  dateDebut: string;
  dateFin: string;
  adresse: string;
  instructions?: string;
}

