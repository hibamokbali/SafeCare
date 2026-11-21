import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TypePrestataire } from '../../models/prestataire';
import { AuthService } from '../../services/auth.service';
import { ClientService } from '../../services/client.service';
import { messageErreur } from '../../services/erreur';
import { PrestataireService } from '../../services/prestataire.service';

@Component({
  selector: 'app-inscription',
  imports: [FormsModule, RouterLink],
  templateUrl: './inscription.html',
  styleUrl: './inscription.css',
})
export class Inscription {
  private clientService = inject(ClientService);
  private prestataireService = inject(PrestataireService);
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  profil: 'CLIENT' | 'PRESTATAIRE' = this.route.snapshot.queryParamMap.get('type') === 'prestataire' ? 'PRESTATAIRE' : 'CLIENT';
  service: TypePrestataire = 'BABYSITTING';
  nom = '';
  prenom = '';
  email = '';
  telephone = '';
  motDePasse = '';
  confirmation = '';
  erreur = '';
  enCours = false;

  inscrire(): void {
    this.erreur = this.verifier();
    if (this.erreur) {
      return;
    }
    this.enCours = true;
    const identite = { nom: this.nom.trim(), prenom: this.prenom.trim(), email: this.email.trim(), telephone: this.telephone.trim() };

    if (this.profil === 'CLIENT') {
      this.clientService.inscrire(identite, this.motDePasse).subscribe({
        next: (c) => {
          this.auth.ouvrirClient(c);
          this.router.navigate(['/client/fiches']);
        },
        error: (err) => this.echec(err)
      });
    } else {
      // le profil (ville, tarif, photo, documents) se complète ensuite dans l'espace prestataire
      this.prestataireService.creer({ ...identite, type: this.service, motDePasse: this.motDePasse }).subscribe({
        next: (p) => {
          this.auth.ouvrirPrestataire(p);
          this.router.navigate(['/prestataire', p.id, 'profil']);
        },
        error: (err) => this.echec(err)
      });
    }
  }

  private echec(err: unknown): void {
    this.enCours = false;
    this.erreur = messageErreur(err, "L'inscription a échoué.");
  }

  private verifier(): string {
    if (!this.nom.trim() || !this.prenom.trim()) { return 'Le nom et le prénom sont obligatoires.'; }
    if (!/^\S+@\S+\.\S+$/.test(this.email.trim())) { return "L'adresse email est invalide."; }
    if (this.motDePasse.length < 6) { return 'Le mot de passe doit contenir au moins 6 caractères.'; }
    if (this.motDePasse !== this.confirmation) { return 'Les deux mots de passe ne sont pas identiques.'; }
    return '';
  }
}
