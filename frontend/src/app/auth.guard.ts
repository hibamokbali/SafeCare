import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Role } from './services/auth.service';

export const roleGuard = (role: Role): CanActivateFn => (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const s = auth.session();

  if (s && s.role === role) {
    // Un prestataire ne consulte que son propre espace : /prestataire/:id
    const id = route.paramMap.get('id');
    if (role === 'PRESTATAIRE' && id && Number(id) !== s.id) {
      return router.createUrlTree(['/prestataire', s.id]);
    }
    return true;
  }
  return router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
};
