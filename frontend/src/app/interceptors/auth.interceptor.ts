import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const token = authService.getAccessToken();
  const withAuth = token ? req.clone({ setHeaders: { Authorization: 'Bearer ' + token } }) : req;

  return next(withAuth).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status !== 401 || req.url.includes('/auth/login') || req.url.includes('/auth/refresh')) {
        return throwError(() => error);
      }

      try {
        return authService.refreshToken().pipe(
          switchMap(() => {
            const refreshedToken = authService.getAccessToken();
            const retryReq = refreshedToken
              ? req.clone({ setHeaders: { Authorization: 'Bearer ' + refreshedToken } })
              : req;
            return next(retryReq);
          }),
          catchError((refreshError) => {
            authService.clearSession();
            router.navigateByUrl('/login');
            return throwError(() => refreshError);
          })
        );
      } catch {
        authService.clearSession();
        router.navigateByUrl('/login');
        return throwError(() => error);
      }
    })
  );
};
