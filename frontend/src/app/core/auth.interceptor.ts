import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { API_URL } from './api';
import { AuthService } from './auth.service';

/**
 * Adds "Authorization: Bearer <token>" to every call to our backend.
 * If the server says 401 (token expired or invalid), the user is sent back to the login page.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const token = auth.token;
  const isOurApi = req.url.startsWith(API_URL);
  const request =
    token && isOurApi ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(request).pipe(
    catchError((err: unknown) => {
      const isLoginCall = req.url.endsWith('/auth/login');
      const isProfileCall = req.url.endsWith('/users/me'); // handled by AuthService.ensureProfile
      if (
        err instanceof HttpErrorResponse &&
        err.status === 401 &&
        token &&
        isOurApi &&
        !isLoginCall &&
        !isProfileCall
      ) {
        auth.clearSession();
        router.navigate(['/login'], { queryParams: { expired: '1' } });
      }
      return throwError(() => err);
    }),
  );
};
