import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { DataDragonService } from './data-dragon.service';

describe('DataDragonService', () => {
  let service: DataDragonService;
  let backend: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(DataDragonService);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('loads the latest version and indexes champions by key and id', async () => {
    const loading = service.load();

    backend.expectOne(`${DataDragonService.BASE_URL}/api/versions.json`).flush(['16.20.1', '16.19.1']);
    await Promise.resolve();
    backend
      .expectOne(`${DataDragonService.BASE_URL}/cdn/16.20.1/data/es_MX/champion.json`)
      .flush({ data: { MonkeyKing: { key: '62', id: 'MonkeyKing', name: 'Wukong' } } });
    await loading;

    expect(service.patch()).toBe('16.20');
    expect(service.championName(62)).toBe('Wukong');
    expect(service.championById('monkeyking')?.key).toBe(62);
    expect(service.championIconUrlByKey(62)).toBe(
      `${DataDragonService.BASE_URL}/cdn/16.20.1/img/champion/MonkeyKing.png`,
    );
    expect(service.itemIconUrl(0)).toBeNull();
  });

  it('falls back to a known version when the CDN fails', async () => {
    const loading = service.load();

    backend.expectOne(`${DataDragonService.BASE_URL}/api/versions.json`).error(new ProgressEvent('error'));
    await Promise.resolve();
    backend
      .expectOne(`${DataDragonService.BASE_URL}/cdn/${DataDragonService.FALLBACK_VERSION}/data/es_MX/champion.json`)
      .error(new ProgressEvent('error'));
    await loading;

    expect(service.version()).toBe(DataDragonService.FALLBACK_VERSION);
    expect(service.championName(62)).toBe('#62');
  });
});
