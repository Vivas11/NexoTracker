import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../../../core/config/app-config';
import { MatchDetail } from '../../../shared/models/match.models';

@Injectable({ providedIn: 'root' })
export class MatchService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(APP_CONFIG).apiUrl;

  getMatch(matchId: string): Observable<MatchDetail> {
    return this.http.get<MatchDetail>(`${this.apiUrl}/matches/${encodeURIComponent(matchId)}`);
  }
}
