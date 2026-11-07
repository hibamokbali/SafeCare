import { Prestataire } from "./prestataire";
import { Visiteur } from "./visiteur";

export interface Message {
    id: number;
    contenu: string;
    dateEnvoi: string;
    expediteur: { id: number };
  }

export interface Conversation {
    id: number;
    visiteur: Visiteur;
    prestataire: Prestataire;
    messages: Message[];
}
