import { Component, computed, inject, input } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';

// carte OpenStreetMap (pas besoin de clé API)
@Component({
  selector: 'app-carte',
  template: `
    @if (disponible()) {
      <iframe class="carte-osm" title="Localisation du prestataire" loading="lazy"
              [src]="urlCarte()"></iframe>
      <a class="lien" [href]="lien()" target="_blank" rel="noopener">
        <i class="bi bi-box-arrow-up-right"></i>Ouvrir dans OpenStreetMap
      </a>
    } @else {
      <p class="aide">Localisation non renseignée.</p>
    }
  `,
  styles: `
    .carte-osm { width: 100%; height: 280px; border: 1px solid var(--bordure); border-radius: 12px; display: block; margin-bottom: 8px; }
    .lien { font-size: 14px; }
  `
})
export class CarteLocalisation {
  private sanitizer = inject(DomSanitizer);

  latitude = input<number | null | undefined>(null);
  longitude = input<number | null | undefined>(null);

  protected disponible = computed(() => {
    const lat = this.latitude();
    const lon = this.longitude();
    return typeof lat === 'number' && typeof lon === 'number' && !(lat === 0 && lon === 0);
  });

  protected urlCarte = computed<SafeResourceUrl>(() => {
    const lat = this.latitude() ?? 0;
    const lon = this.longitude() ?? 0;
    const d = 0.01;
    const url = 'https://www.openstreetmap.org/export/embed.html'
      + `?bbox=${lon - d},${lat - d},${lon + d},${lat + d}&layer=mapnik&marker=${lat},${lon}`;
    return this.sanitizer.bypassSecurityTrustResourceUrl(url);
  });

  protected lien = computed(() => {
    const lat = this.latitude() ?? 0;
    const lon = this.longitude() ?? 0;
    return `https://www.openstreetmap.org/?mlat=${lat}&mlon=${lon}#map=14/${lat}/${lon}`;
  });
}
