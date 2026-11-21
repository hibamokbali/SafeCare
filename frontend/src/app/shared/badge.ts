import { Component, computed, input } from '@angular/core';
import { infoBadge } from '../models/badge';
import { Badge } from '../models/prestataire';

// Petit badge (Aucun / Bronze / Argent / Or / Platine) réutilisé dans les listes, profils et pages admin
@Component({
  selector: 'app-badge',
  template: `
    <span class="badge-niveau" [class]="'badge-niveau b-' + info().code.toLowerCase()" [title]="'Badge ' + info().libelle">
      <i class="bi" [class]="info().icone"></i>{{ info().code === 'AUCUN' ? 'Sans badge' : info().libelle }}
    </span>
  `
})
export class BadgeNiveau {
  badge = input<Badge | undefined>();
  info = computed(() => infoBadge(this.badge()));
}
