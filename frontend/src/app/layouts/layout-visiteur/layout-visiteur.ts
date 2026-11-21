import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-layout-visiteur',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './layout-visiteur.html',
})
export class LayoutVisiteur {
  protected auth = inject(AuthService);
  private router = inject(Router);

  deconnecter(): void {
    this.auth.deconnecter();
    this.router.navigate(['/']);
  }
}
