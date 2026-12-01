import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../../../core/config/app-config';
import { RankingPage } from '../../../shared/models/ranking.models';
import { SummonerProfile } from '../../../shared/models/summoner.models';

export type RankedQueue = 'solo' | 'flex';

export interface RankingFilters {
  readonly server: string;
  readonly queue: RankedQueue;
  readonly tier: string;
  /** Ignored by the backend for MASTER and above. */
  readonly division: string;
  readonly page: number;
}

@Injectable({ providedIn: 'root' })
export class RankingService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(APP_CONFIG).apiUrl;

  getRanking({ server, queue, tier, division, page }: RankingFilters): Observable<RankingPage> {
    return this.http.get<RankingPage>(`${this.apiUrl}/rankings/${encodeURIComponent(server)}/${queue}`, {
      params: { tier, division, page },
    });
  }

  /**
   * Rankings only carry PUUIDs: this imports a player that NexoTracker does not track yet, so the
   * profile page (addressed by Riot ID) can be opened.
   */
  resolvePlayer(puuid: string, server: string): Observable<SummonerProfile> {
    return this.http.get<SummonerProfile>(`${this.apiUrl}/summoners/${encodeURIComponent(puuid)}`, {
      params: { server },
    });
  }
}
