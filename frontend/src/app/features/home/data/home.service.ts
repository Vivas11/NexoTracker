import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../../../core/config/app-config';
import { ChampionRotation } from '../../../shared/models/champion.models';
import { ServerStatus } from '../../../shared/models/status.models';

@Injectable({ providedIn: 'root' })
export class HomeService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(APP_CONFIG).apiUrl;

  getRotation(server: string): Observable<ChampionRotation> {
    return this.http.get<ChampionRotation>(`${this.apiUrl}/champions/rotation/${encodeURIComponent(server)}`);
  }

  getStatus(server: string): Observable<ServerStatus> {
    return this.http.get<ServerStatus>(`${this.apiUrl}/servers/${encodeURIComponent(server)}/status`, {
      params: { locale: 'es_MX' },
    });
  }
}
