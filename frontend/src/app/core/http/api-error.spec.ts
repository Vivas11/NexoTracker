import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './api-error';

describe('ApiError.fromHttpError', () => {
  it('uses the problem detail of the backend', () => {
    const error = ApiError.fromHttpError(
      new HttpErrorResponse({
        status: 404,
        error: { type: 'urn:problem-type:not-found', detail: 'Riot account Nobody#0000 was not found' },
      }),
    );

    expect(error.status).toBe(404);
    expect(error.isNotFound).toBe(true);
    expect(error.message).toBe('Riot account Nobody#0000 was not found');
    expect(error.type).toBe('urn:problem-type:not-found');
  });

  it('collects the first message of each invalid field', () => {
    const error = ApiError.fromHttpError(
      new HttpErrorResponse({
        status: 400,
        error: {
          detail: 'The request contains invalid fields.',
          errors: [
            { field: 'count', message: 'must be less than or equal to 20' },
            { field: 'count', message: 'ignored' },
          ],
        },
      }),
    );

    expect(error.fieldErrors).toEqual({ count: 'must be less than or equal to 20' });
  });

  it('explains network failures and unknown server errors', () => {
    expect(ApiError.fromHttpError(new HttpErrorResponse({ status: 0 })).message).toContain('conectar');
    expect(ApiError.fromHttpError(new HttpErrorResponse({ status: 503 })).message).toContain('Riot');
    expect(ApiError.fromHttpError(new HttpErrorResponse({ status: 500, error: 'boom' })).message).toContain(
      'servidor',
    );
  });
});
