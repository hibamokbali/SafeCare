import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-layout-admin',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './layout-admin.html',
})
export class LayoutAdmin {
  private auth = inject(AuthService);
  private router = inject(Router);

  deconnecter(): void {
    this.auth.deconnecter();
    this.router.navigate(['/prestataires']);
  }
}
