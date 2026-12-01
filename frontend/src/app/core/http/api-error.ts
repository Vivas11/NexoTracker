import { HttpErrorResponse } from '@angular/common/http';

/** RFC 9457 problem returned by the backend (`application/problem+json`). */
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  errors?: { field: string; message: string }[];
}

/**
 * Normalized HTTP error. Every failed request reaching a component or service is an `ApiError`,
 * whatever the original shape (problem detail, network failure, unexpected body).
 */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    override readonly message: string,
    /** Field name → message, from validation problems. */
    readonly fieldErrors: Readonly<Record<string, string>> = {},
    readonly type?: string,
  ) {
    super(message);
    this.name = 'ApiError';
  }

  get isNotFound(): boolean {
    return this.status === 404;
  }

  static fromHttpError(error: HttpErrorResponse): ApiError {
    if (error.status === 0) {
      return new ApiError(0, 'No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.');
    }
    const problem = isProblemDetail(error.error) ? error.error : undefined;
    const fieldErrors: Record<string, string> = {};
    for (const { field, message } of problem?.errors ?? []) {
      fieldErrors[field] ??= message;
    }
    const message = problem?.detail ?? problem?.title ?? defaultMessage(error.status);
    return new ApiError(error.status, message, fieldErrors, problem?.type);
  }
}

function isProblemDetail(body: unknown): body is ProblemDetail {
  return typeof body === 'object' && body !== null && ('detail' in body || 'title' in body);
}

function defaultMessage(status: number): string {
  if (status === 503) {
    return 'La API de Riot está saturada. Inténtalo de nuevo en unos segundos.';
  }
  if (status >= 500) {
    return 'El servidor no pudo completar la solicitud. Inténtalo más tarde.';
  }
  return 'No se pudo completar la solicitud.';
}
