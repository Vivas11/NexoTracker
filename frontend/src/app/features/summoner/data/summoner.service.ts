import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../../../core/config/app-config';
import { ChampionPerformance } from '../../../shared/models/champion.models';
import { LiveGame } from '../../../shared/models/live-game.models';
import { MatchSummary } from '../../../shared/models/match.models';
import { ChampionMastery, SummonerProfile } from '../../../shared/models/summoner.models';

/** Summoner endpoints. Every path segment that comes from a user is URL-encoded. */
@Injectable({ providedIn: 'root' })
export class SummonerService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(APP_CONFIG).apiUrl;

  getProfile(server: string, gameName: string, tagLine: string): Observable<SummonerProfile> {
    const path = [server, gameName, tagLine].map(encodeURIComponent).join('/');
    return this.http.get<SummonerProfile>(`${this.apiUrl}/summoners/${path}`);
  }

  /** Opens any player by PUUID (e.g. from a ranking); untracked players are imported from `server`. */
  getProfileByPuuid(puuid: string, server: string): Observable<SummonerProfile> {
    return this.http.get<SummonerProfile>(`${this.summoner(puuid)}`, { params: { server } });
  }

  refresh(puuid: string): Observable<SummonerProfile> {
    return this.http.post<SummonerProfile>(`${this.summoner(puuid)}/refresh`, null);
  }

  getMasteries(puuid: string, limit: number): Observable<ChampionMastery[]> {
    return this.http.get<ChampionMastery[]>(`${this.summoner(puuid)}/masteries`, { params: { limit } });
  }

  getMatches(puuid: string, start: number, count: number): Observable<MatchSummary[]> {
    return this.http.get<MatchSummary[]>(`${this.summoner(puuid)}/matches`, { params: { start, count } });
  }

  getChampionStats(puuid: string): Observable<ChampionPerformance[]> {
    return this.http.get<ChampionPerformance[]>(`${this.summoner(puuid)}/champion-stats`);
  }

  /** `null` when the player is not in a game (204). */
  getLiveGame(puuid: string): Observable<LiveGame | null> {
    return this.http.get<LiveGame | null>(`${this.summoner(puuid)}/live-game`);
  }

  private summoner(puuid: string): string {
    return `${this.apiUrl}/summoners/${encodeURIComponent(puuid)}`;
  }
}
