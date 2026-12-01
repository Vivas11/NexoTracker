import { WritableSignal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';
import { ApiError } from '../../core/http/api-error';

/** State of data loaded from the API, rendered with `@switch (state.status)`. */
export type LoadState<T> =
  | { readonly status: 'loading' }
  | { readonly status: 'ready'; readonly value: T }
  | { readonly status: 'error'; readonly error: ApiError };

export const LOADING: LoadState<never> = { status: 'loading' };

/**
 * Loads `source` into `target`: loading first, then the value or the error. Returns the subscription so
 * an effect can cancel it when its inputs change (`onCleanup(() => sub.unsubscribe())`).
 */
export function loadInto<T>(target: WritableSignal<LoadState<T>>, source: Observable<T>): Subscription {
  target.set(LOADING);
  return source.subscribe({
    next: (value) => target.set({ status: 'ready', value }),
    error: (error: unknown) =>
      target.set({
        status: 'error',
        error: error instanceof ApiError ? error : new ApiError(0, 'Ocurrió un error inesperado.'),
      }),
  });
}
