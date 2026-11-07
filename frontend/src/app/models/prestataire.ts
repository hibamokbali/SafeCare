export interface Prestataire {
    id: number;
    nom: string;
    prenom: string;
    email: string;
    telephone: string;
    ville: string;
    tarifHoraire: number;
    type: 'BABYSITTING' | 'PETSITTING';   // envoyé par getType() côté Spring
}
