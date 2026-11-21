import { Badge } from './prestataire';

export interface InfoBadge {
  code: Badge;
  libelle: string;
  min: number;
  max: number;
  icone: string;
}

// Seuils du score sur 20 (API Sprint 3)
export const BADGES: InfoBadge[] = [
  { code: 'AUCUN',   libelle: 'Aucun badge', min: 0,  max: 9,  icone: 'bi-x-circle' },
  { code: 'BRONZE',  libelle: 'Bronze',      min: 10, max: 12, icone: 'bi-award' },
  { code: 'ARGENT',  libelle: 'Argent',      min: 13, max: 15, icone: 'bi-award-fill' },
  { code: 'OR',      libelle: 'Or',          min: 16, max: 17, icone: 'bi-trophy-fill' },
  { code: 'PLATINE', libelle: 'Platine',     min: 18, max: 20, icone: 'bi-gem' }
];

export function infoBadge(code: Badge | undefined): InfoBadge {
  return BADGES.find(b => b.code === code) ?? BADGES[0];
}

// même règle que le back : utile pour l'aperçu d'une sanction avant de l'appliquer
export function badgePourScore(score: number): InfoBadge {
  return [...BADGES].reverse().find(b => score >= b.min) ?? BADGES[0];
}

export function badgeSuivant(code: Badge | undefined): InfoBadge | undefined {
  const i = BADGES.findIndex(b => b.code === (code ?? 'AUCUN'));
  return i >= 0 && i < BADGES.length - 1 ? BADGES[i + 1] : undefined;
}

// Bonus des avis : moyenne ≥ 4,5 → +3 ; ≥ 3,5 → +2 ; ≥ 2,5 → +1
export function bonusAvis(noteMoyenne: number): number {
  if (noteMoyenne >= 4.5) return 3;
  if (noteMoyenne >= 3.5) return 2;
  if (noteMoyenne >= 2.5) return 1;
  return 0;
}
