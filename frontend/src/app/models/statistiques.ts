import { Badge } from './prestataire';

export interface Statistiques {
  nbClients: number;
  nbPrestataires: number;
  prestatairesEnAttente: number;
  prestatairesApprouves: number;
  prestatairesRefuses: number;
  nbReservations: number;
  reservationsEnAttente: number;
  reservationsConfirmees: number;
  reservationsAnnulees: number;
  montantTotalConfirme: number;
  nbEvaluations: number;
  noteMoyenneGlobale: number;
  prestatairesParBadge: Record<Badge, number>;
}
