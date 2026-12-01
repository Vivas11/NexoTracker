import { HttpClient, HttpContext } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { catchError, firstValueFrom, map, of, switchMap } from 'rxjs';
import { SILENT_ERRORS } from '../http/error.interceptor';

/** A champion of the Data Dragon catalog. */
export interface ChampionInfo {
  /** Numeric key used by the Riot API (`championId`), e.g. 62. */
  readonly key: number;
  /** Data Dragon id used in image URLs and routes, e.g. `MonkeyKing`. */
  readonly id: string;
  /** Display name in Spanish, e.g. `Wukong`. */
  readonly name: string;
}

interface ChampionCatalog {
  data: Record<string, { key: string; id: string; name: string }>;
}

/**
 * Static game data from Riot's Data Dragon CDN: images and the champion catalog. The backend only
 * stores ids; this service turns them into names and image URLs.
 *
 * {@link load} runs once before the application starts (see app.config.ts). If the CDN cannot be
 * reached, a known version is used and champion names fall back to their ids.
 */
@Injectable({ providedIn: 'root' })
export class DataDragonService {
  static readonly BASE_URL = 'https://ddragon.leagueoflegends.com';
  static readonly FALLBACK_VERSION = '16.14.1';
  static readonly LOCALE = 'es_MX';

  private readonly http = inject(HttpClient);
  private readonly currentVersion = signal(DataDragonService.FALLBACK_VERSION);
  private readonly byKey = new Map<number, ChampionInfo>();
  private readonly byId = new Map<string, ChampionInfo>();

  /** Full Data Dragon version, e.g. `16.14.1`. */
  readonly version = this.currentVersion.asReadonly();
  /** Game patch, e.g. `16.14`. */
  readonly patch = computed(() => this.currentVersion().split('.').slice(0, 2).join('.'));

  load(): Promise<void> {
    const context = new HttpContext().set(SILENT_ERRORS, true);
    return firstValueFrom(
      this.http.get<string[]>(`${DataDragonService.BASE_URL}/api/versions.json`, { context }).pipe(
        map((versions) => versions[0] ?? DataDragonService.FALLBACK_VERSION),
        catchError(() => of(DataDragonService.FALLBACK_VERSION)),
        switchMap((version) => {
          this.currentVersion.set(version);
          const url = `${this.cdn()}/data/${DataDragonService.LOCALE}/champion.json`;
          return this.http.get<ChampionCatalog>(url, { context }).pipe(catchError(() => of(null)));
        }),
        map((catalog) => this.index(catalog)),
      ),
    );
  }

  /** Champion by Riot API key (`championId`). */
  champion(key: number): ChampionInfo | undefined {
    return this.byKey.get(key);
  }

  /** Champion by Data Dragon id (`MonkeyKing`), case-insensitive. */
  championById(id: string): ChampionInfo | undefined {
    return this.byId.get(id.toLowerCase());
  }

  /** Display name of a champion key; falls back to the key when the catalog is unavailable. */
  championName(key: number): string {
    return this.champion(key)?.name ?? `#${key}`;
  }

  profileIconUrl(iconId: number): string {
    return `${this.cdn()}/img/profileicon/${iconId}.png`;
  }

  /** Square portrait by Data Dragon id (match-v5 `championName` is that id). */
  championIconUrl(championId: string): string {
    return `${this.cdn()}/img/champion/${championId}.png`;
  }

  /** Square portrait by Riot API key; `null` when the champion is unknown. */
  championIconUrlByKey(key: number): string | null {
    const champion = this.champion(key);
    return champion ? this.championIconUrl(champion.id) : null;
  }

  /** Item image; `null` for empty slots (id 0). */
  itemIconUrl(itemId: number | null | undefined): string | null {
    return itemId ? `${this.cdn()}/img/item/${itemId}.png` : null;
  }

  private cdn(): string {
    return `${DataDragonService.BASE_URL}/cdn/${this.currentVersion()}`;
  }

  private index(catalog: ChampionCatalog | null): void {
    for (const entry of Object.values(catalog?.data ?? {})) {
      const champion: ChampionInfo = { key: Number(entry.key), id: entry.id, name: entry.name };
      this.byKey.set(champion.key, champion);
      this.byId.set(champion.id.toLowerCase(), champion);
    }
  }
}
