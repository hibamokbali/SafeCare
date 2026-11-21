import { Component, input, OnInit, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Prestataire, StatutCompte, TypePrestataire } from '../models/prestataire';
import { VILLES } from '../models/villes';
import { photoUrl } from '../services/photo';

export interface SoumissionPrestataire {
  prestataire: Partial<Prestataire>;
  fichiers: File[];
  photo: File | null;
}

@Component({
  selector: 'app-form-prestataire',
  imports: [FormsModule],
  templateUrl: './form-prestataire.html'
})
export class FormPrestataire implements OnInit {
  initial = input<Prestataire | null>(null);
  avecDocuments = input(false);
  avecStatut = input(false);
  avecMotDePasse = input(false);
  libelleBouton = input('Enregistrer');
  enCours = input(false);
  erreur = input('');
  soumis = output<SoumissionPrestataire>();

  villes = VILLES;
  typeFige = false;   // on ne change pas le type d'un prestataire existant

  type: TypePrestataire = 'BABYSITTING';
  prenom = '';
  nom = '';
  email = '';
  telephone = '';
  ville = '';
  tarifHoraire: number | null = null;
  description = '';
  photo = '';
  photoFichier: File | null = null;
  apercuPhoto = '';
  survol = false;
  latitude: number | null = null;
  longitude: number | null = null;
  nbEnfantsMax: number | null = 1;
  premiersSecours = false;
  typesAnimaux = '';
  possedeJardin = false;
  statutCompte: StatutCompte = 'APPROUVE';
  fichiers: File[] = [];
  motDePasse = '';
  confirmation = '';

  erreurLocale = '';

  ngOnInit(): void {
    const p = this.initial();
    if (!p) {
      return;
    }
    this.typeFige = true;
    this.type = p.type;
    this.prenom = p.prenom;
    this.nom = p.nom;
    this.email = p.email;
    this.telephone = p.telephone ?? '';
    this.ville = p.ville;
    this.tarifHoraire = p.tarifHoraire;
    this.description = p.description ?? '';
    this.photo = p.photo ?? '';
    this.apercuPhoto = p.photo ? photoUrl(p) : '';
    this.latitude = p.latitude ?? null;
    this.longitude = p.longitude ?? null;
    this.nbEnfantsMax = p.nbEnfantsMax ?? 1;
    this.premiersSecours = !!p.premiersSecours;
    this.typesAnimaux = p.typesAnimaux ?? '';
    this.possedeJardin = !!p.possedeJardin;
    this.statutCompte = p.statutCompte ?? 'APPROUVE';
  }

  // Une ville connue préremplit la latitude / longitude (modifiables ensuite)
  villeChoisie(): void {
    const v = VILLES.find(x => x.nom.toLowerCase() === this.ville.trim().toLowerCase());
    if (v) {
      this.latitude = v.latitude;
      this.longitude = v.longitude;
    }
  }

  utiliserMaPosition(): void {
    if (!navigator.geolocation) {
      this.erreurLocale = "La géolocalisation n'est pas disponible sur ce navigateur.";
      return;
    }
    navigator.geolocation.getCurrentPosition(
      pos => {
        this.latitude = Math.round(pos.coords.latitude * 1e6) / 1e6;
        this.longitude = Math.round(pos.coords.longitude * 1e6) / 1e6;
        this.erreurLocale = '';
      },
      () => this.erreurLocale = "Position refusée ou indisponible : saisissez-la à la main."
    );
  }

  choisirPhoto(event: Event): void {
    const f = (event.target as HTMLInputElement).files?.[0];
    if (f) { this.prendrePhoto(f); }
  }

  deposerPhoto(event: DragEvent): void {
    event.preventDefault();
    this.survol = false;
    const f = event.dataTransfer?.files?.[0];
    if (f) { this.prendrePhoto(f); }
  }

  private prendrePhoto(f: File): void {
    if (!f.type.startsWith('image/')) {
      this.erreurLocale = 'La photo doit être une image (JPG ou PNG).';
      return;
    }
    if (f.size > 5 * 1024 * 1024) {
      this.erreurLocale = 'La photo ne doit pas dépasser 5 Mo.';
      return;
    }
    this.erreurLocale = '';
    this.photoFichier = f;
    this.apercuPhoto = URL.createObjectURL(f);
  }

  choisirFichiers(event: Event): void {
    this.fichiers = Array.from((event.target as HTMLInputElement).files ?? []);
  }

  envoyer(): void {
    this.erreurLocale = '';
    const message = this.verifier();
    if (message) {
      this.erreurLocale = message;
      return;
    }

    const base: Partial<Prestataire> = {
      id: this.initial()?.id,
      type: this.type,
      prenom: this.prenom.trim(),
      nom: this.nom.trim(),
      email: this.email.trim(),
      telephone: this.telephone.trim(),
      ville: this.ville.trim(),
      tarifHoraire: Number(this.tarifHoraire),
      description: this.description.trim(),
      photo: this.photo.trim(),
      latitude: this.latitude ?? 0,
      longitude: this.longitude ?? 0,
      // modification : on garde le statut actuel
      statutCompte: this.avecStatut() ? this.statutCompte : this.statutConserve()
    };
    const prestataire: Partial<Prestataire> = this.type === 'BABYSITTING'
      ? { ...base, nbEnfantsMax: Number(this.nbEnfantsMax), premiersSecours: this.premiersSecours }
      : { ...base, typesAnimaux: this.typesAnimaux.trim(), possedeJardin: this.possedeJardin };

    if (this.avecMotDePasse()) {
      prestataire.motDePasse = this.motDePasse;
    }
    this.soumis.emit({ prestataire, fichiers: this.fichiers, photo: this.photoFichier });
  }

  private statutConserve(): StatutCompte {
    const p = this.initial();
    return p ? (p.statutCompte ?? 'APPROUVE') : 'EN_ATTENTE';
  }

  private verifier(): string {
    if (!this.prenom.trim() || !this.nom.trim()) { return 'Le prénom et le nom sont obligatoires.'; }
    if (!/^\S+@\S+\.\S+$/.test(this.email.trim())) { return "L'adresse email est invalide."; }
    if (!this.ville.trim()) { return 'La ville est obligatoire.'; }
    if (!this.tarifHoraire || this.tarifHoraire <= 0) { return 'Le tarif horaire doit être supérieur à 0.'; }
    if (this.type === 'BABYSITTING' && (!this.nbEnfantsMax || this.nbEnfantsMax < 1)) {
      return "Indiquez le nombre maximum d'enfants (au moins 1).";
    }
    if (this.type === 'PETSITTING' && !this.typesAnimaux.trim()) {
      return 'Indiquez les types d\'animaux acceptés.';
    }
    if (this.avecMotDePasse() && this.motDePasse.length < 6) {
      return 'Le mot de passe doit contenir au moins 6 caractères.';
    }
    if (this.avecMotDePasse() && this.motDePasse !== this.confirmation) {
      return 'Les deux mots de passe ne sont pas identiques.';
    }
    if (this.avecDocuments() && this.fichiers.length === 0) {
      return 'Joignez au moins un document justificatif (pièce d\'identité, diplôme, attestation…).';
    }
    return '';
  }
}
