export interface Client {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
}

export interface Enfant {
  id?: number;
  prenom: string;
  age: number;
  besoinsParticuliers?: string;
}

export interface Animal {
  id?: number;
  nom: string;
  espece: string;
  age: number;
  besoinsParticuliers?: string;
}
