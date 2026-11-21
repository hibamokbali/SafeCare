import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService, Session } from '../../services/auth.service';
import { messageErreur } from '../../services/erreur';

@Component({
  selector: 'app-connexion',
  imports: [FormsModule, RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.css',
})
export class Connexion {
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  email = '';
  motDePasse = '';
  erreur = '';
  enCours = false;

  connecter(): void {
    this.erreur = '';
    if (!this.email.trim() || !this.motDePasse) {
      this.erreur = 'Saisissez votre email et votre mot de passe.';
      return;
    }
    this.enCours = true;

    const appel = this.auth.connecter(this.email, this.motDePasse);

    appel.subscribe({
      next: (s) => {
        this.enCours = false;
        this.continuer(s);
      },
      error: (err) => {
        this.enCours = false;
        this.erreur = messageErreur(err, 'Connexion impossible.');
      }
    });
  }

  private continuer(s: Session): void {
    const retour = this.route.snapshot.queryParamMap.get('retour');
    if (retour && retour.startsWith('/')) {
      this.router.navigateByUrl(retour);
    } else if (s.role === 'ADMIN') {
      this.router.navigate(['/admin']);
    } else if (s.role === 'PRESTATAIRE') {
      this.router.navigate(['/prestataire', s.id]);
    } else {
      this.router.navigate(['/prestataires']);
    }
  }
}
