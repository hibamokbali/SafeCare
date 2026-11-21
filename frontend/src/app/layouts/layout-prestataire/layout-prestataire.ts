import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Prestataire } from '../../models/prestataire';
import { AuthService } from '../../services/auth.service';
import { PrestataireService } from '../../services/prestataire.service';

@Component({
  selector: 'app-layout-prestataire',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './layout-prestataire.html',
})
export class LayoutPrestataire implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private prestataireService = inject(PrestataireService);
  private auth = inject(AuthService);

  prestataire?: Prestataire;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.prestataireService.trouver(id).subscribe({ next: (p) => this.prestataire = p });
  }

  deconnecter(): void {
    this.auth.deconnecter();
    this.router.navigate(['/prestataires']);
  }
}
