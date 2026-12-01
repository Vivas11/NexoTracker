import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../../../core/config/app-config';
import { ChampionStats } from '../../../shared/models/champion.models';

@Injectable({ providedIn: 'root' })
export class ChampionService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(APP_CONFIG).apiUrl;

  /** Statistics over every stored match; `championName` is the Data Dragon id (`MonkeyKing`). */
  getStats(championName: string): Observable<ChampionStats> {
    return this.http.get<ChampionStats>(`${this.apiUrl}/champions/${encodeURIComponent(championName)}/stats`);
  }
}
