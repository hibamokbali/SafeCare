import { Component, computed, input } from '@angular/core';
import { Reservation, statutAffiche } from '../models/reservation';

@Component({
  selector: 'app-statut-reservation',
  template: `
    @switch (statut()) {
      @case ('EN_ATTENTE') { <span class="tag tag-attente"><i class="bi bi-hourglass-split"></i>En attente</span> }
      @case ('CONFIRMEE')  { <span class="tag tag-confirme"><i class="bi bi-check-lg"></i>Confirmée</span> }
      @case ('TERMINEE')   { <span class="tag tag-termine"><i class="bi bi-flag"></i>Terminée</span> }
      @case ('ANNULEE')    { <span class="tag tag-annule"><i class="bi bi-slash-circle"></i>Annulée</span> }
    }
  `
})
export class StatutReservationTag {
  reservation = input.required<Reservation>();
  statut = computed(() => statutAffiche(this.reservation()));
}
