export interface Evaluation {
  id: number;
  note: number;            // 1 à 5
  commentaire?: string;
  dateEvaluation: string;
}

export interface DemandeEvaluation {
  note: number;
  commentaire: string;
}
