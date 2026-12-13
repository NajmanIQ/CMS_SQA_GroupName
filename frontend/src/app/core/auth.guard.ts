import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from './auth.service';

/** Pages that need a logged-in user. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth
    .ensureProfile()
    .pipe(map((profile) => (profile ? true : router.createUrlTree(['/login']))));
};

/** Pages for organisers only. Participants are sent back to the conference list. */
export const organiserGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.ensureProfile().pipe(
    map((profile) => {
      if (!profile) {
        return router.createUrlTree(['/login']);
      }
      return profile.role === 'ORGANISER' ? true : router.createUrlTree(['/conferences']);
    }),
  );
};
