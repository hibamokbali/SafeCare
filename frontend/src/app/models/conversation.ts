import { Prestataire } from './prestataire';
import { Client } from './client';

export interface Message {
  id: number;
  contenu: string;
  dateEnvoi: string;
  expediteur: { id: number };
}

export interface Conversation {
  id: number;
  client: Client;
  prestataire: Prestataire;
  messages: Message[];
}
