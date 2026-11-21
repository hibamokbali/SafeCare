import { Component, computed, input, output } from '@angular/core';

// Affiche une note sur 5 (lecture seule) ou permet de la choisir (modifiable)
@Component({
  selector: 'app-etoiles',
  template: `
    @if (modifiable()) {
      <div class="etoiles etoiles-saisie" role="radiogroup" aria-label="Note de 1 à 5">
        @for (n of cases; track n) {
          <button type="button" role="radio" [attr.aria-checked]="note() === n"
                  [attr.aria-label]="n + ' sur 5'" (click)="choisir.emit(n)">
            <i class="bi" [class.bi-star-fill]="n <= note()" [class.bi-star]="n > note()"></i>
          </button>
        }
      </div>
    } @else {
      <span class="etoiles" [attr.aria-label]="'Note : ' + note() + ' sur 5'">
        @for (n of cases; track n) {
          <i class="bi" [class.bi-star-fill]="n <= pleines()" [class.bi-star-half]="n > pleines() && n - 0.5 <= note()"
             [class.bi-star]="n > pleines() && n - 0.5 > note()"></i>
        }
      </span>
    }
  `
})
export class Etoiles {
  note = input<number>(0);
  modifiable = input(false);
  choisir = output<number>();
  cases = [1, 2, 3, 4, 5];
  pleines = computed(() => Math.floor(this.note()));
}
