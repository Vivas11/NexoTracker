import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { NotificationService } from '../notifications/notification.service';
import { ApiError } from './api-error';
import { errorInterceptor } from './error.interceptor';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let notifications: NotificationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([errorInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    notifications = TestBed.inject(NotificationService);
  });

  afterEach(() => backend.verify());

  it('turns errors into ApiError and leaves 4xx to the caller', () => {
    let received: unknown;
    http.get('/api/summoners/LAN/Nobody/0000').subscribe({ error: (error) => (received = error) });

    backend
      .expectOne('/api/summoners/LAN/Nobody/0000')
      .flush({ detail: 'Riot account Nobody#0000 was not found' }, { status: 404, statusText: 'Not Found' });

    expect(received).toBeInstanceOf(ApiError);
    expect((received as ApiError).status).toBe(404);
    expect(notifications.notifications()).toEqual([]);
  });

  it('shows a toast when the server fails', () => {
    http.get('/api/rankings/LAN/solo').subscribe({ error: () => undefined });

    backend
      .expectOne('/api/rankings/LAN/solo')
      .flush({ detail: 'Riot API rate limit reached. Try again later.' }, { status: 503, statusText: 'Unavailable' });

    expect(notifications.notifications().map((n) => n.message)).toEqual([
      'Riot API rate limit reached. Try again later.',
    ]);
  });
});
