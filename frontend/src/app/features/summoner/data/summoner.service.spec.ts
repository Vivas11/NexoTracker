import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { SummonerService } from './summoner.service';

describe('SummonerService', () => {
  let service: SummonerService;
  let backend: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(SummonerService);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('encodes Riot IDs in the profile path', () => {
    service.getProfile('LAN', 'Hide on bush', 'L#1').subscribe();

    expect(backend.expectOne('/api/summoners/LAN/Hide%20on%20bush/L%231').request.method).toBe('GET');
  });

  it('pages the match history and refreshes with POST', () => {
    service.getMatches('p-1', 10, 10).subscribe();
    service.refresh('p-1').subscribe();

    expect(backend.expectOne('/api/summoners/p-1/matches?start=10&count=10').request.method).toBe('GET');
    expect(backend.expectOne('/api/summoners/p-1/refresh').request.method).toBe('POST');
  });

  it('turns the 204 of the live game into null', () => {
    let game: unknown = 'pending';
    service.getLiveGame('p-1').subscribe((value) => (game = value));

    backend.expectOne('/api/summoners/p-1/live-game').flush(null, { status: 204, statusText: 'No Content' });

    expect(game).toBeNull();
  });
});
