import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '../notifications/notification.service';
import { ApiError } from './api-error';

/** Set on requests whose failures the caller handles quietly (e.g. Data Dragon falls back). */
export const SILENT_ERRORS = new HttpContextToken<boolean>(() => false);

/**
 * Converts every HTTP failure into an {@link ApiError} and shows a toast for the failures no page can
 * fix: network errors and 5xx (Riot API down or rate limited). 4xx errors are left to the caller,
 * which knows how to present them (e.g. "summoner not found").
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }
      const apiError = ApiError.fromHttpError(error);
      if (!req.context.get(SILENT_ERRORS) && (apiError.status === 0 || apiError.status >= 500)) {
        notifications.error(apiError.message);
      }
      return throwError(() => apiError);
    }),
  );
};
