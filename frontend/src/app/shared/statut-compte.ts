import { Component, input } from '@angular/core';
import { StatutCompte } from '../models/prestataire';

@Component({
  selector: 'app-statut-compte',
  template: `
    @switch (statut()) {
      @case ('EN_ATTENTE') { <span class="tag tag-attente">En attente de validation</span> }
      @case ('REFUSE') { <span class="tag tag-refuse">Compte refusé</span> }
      @default { <span class="tag tag-confirme">Compte approuvé</span> }
    }
  `
})
export class StatutCompteTag {
  statut = input<StatutCompte | undefined>();
}
