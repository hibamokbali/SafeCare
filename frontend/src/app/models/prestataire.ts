export type TypePrestataire = 'BABYSITTING' | 'PETSITTING';
export type StatutCompte = 'EN_ATTENTE' | 'APPROUVE' | 'REFUSE';
export type JourSemaine =
  'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export interface Disponibilite {
  id?: number;
  jour: JourSemaine;
  heureDebut: string;   // "08:00:00" renvoyé par Spring ; "08:00" accepté à l'envoi
  heureFin: string;
}

export interface DocumentPrestataire {
  id?: number;
  nomFichier: string;
  chemin: string;
  dateDepot?: string;
}

export type Badge = 'AUCUN' | 'BRONZE' | 'ARGENT' | 'OR' | 'PLATINE';

export interface CritereScore {
  id: number;
  libelle: string;
  points: number;
  pointsMax: number;
}

export interface Prestataire {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  ville: string;
  tarifHoraire: number;
  type: TypePrestataire;
  description?: string;
  photo?: string;
  latitude?: number;
  longitude?: number;
  statutCompte?: StatutCompte;
  motDePasse?: string;
  documents?: DocumentPrestataire[];
  disponibilites?: Disponibilite[];
  nbEnfantsMax?: number;
  premiersSecours?: boolean;
  typesAnimaux?: string;
  possedeJardin?: boolean;
  // Sprint 3 : score sur 20, badge, note moyenne des avis, pénalité, critères notés par l'admin
  score?: number;
  badge?: Badge;
  noteMoyenne?: number;
  penalite?: number;
  criteres?: CritereScore[];
}

export function estApprouve(p: Prestataire): boolean {
  return !p.statutCompte || p.statutCompte === 'APPROUVE';
}

export const JOURS: { valeur: JourSemaine; libelle: string }[] = [
  { valeur: 'MONDAY', libelle: 'Lundi' },
  { valeur: 'TUESDAY', libelle: 'Mardi' },
  { valeur: 'WEDNESDAY', libelle: 'Mercredi' },
  { valeur: 'THURSDAY', libelle: 'Jeudi' },
  { valeur: 'FRIDAY', libelle: 'Vendredi' },
  { valeur: 'SATURDAY', libelle: 'Samedi' },
  { valeur: 'SUNDAY', libelle: 'Dimanche' }
];
