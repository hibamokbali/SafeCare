import { environment } from '../../environments/environment';
import { Prestataire } from '../models/prestataire';

// photo déposée (servie par le back) ou image de démonstration (dossier public)
export function photoUrl(p: Prestataire): string {
  if (!p.photo) {
    return 'images/prestataires/' + p.id + '.png';
  }
  if (p.photo.startsWith('images/') || p.photo.startsWith('http')) {
    return p.photo;
  }
  return `${environment.apiUrl}/prestataires/${p.id}/photo?v=${encodeURIComponent(p.photo)}`;
}
