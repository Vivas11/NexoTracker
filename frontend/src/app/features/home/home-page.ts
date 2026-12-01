import { ChangeDetectionStrategy, Component, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { LOADING, LoadState, loadInto } from '../../shared/data/load-state';
import { DEFAULT_SERVER, parseRiotId, profileRoute } from '../../shared/lol/servers';
import { ChampionRotation } from '../../shared/models/champion.models';
import { ServerStatus } from '../../shared/models/status.models';
import { StatePanel } from '../../shared/ui/state-panel';
import { ChampionRotationGrid } from './components/champion-rotation-grid';
import { SearchHero } from './components/search-hero';
import { ServerStatusCard } from './components/server-status-card';
import { HomeService } from './data/home.service';

/** Search, free rotation and server health of the selected server. */
@Component({
  selector: 'app-home-page',
  imports: [ChampionRotationGrid, SearchHero, ServerStatusCard, StatePanel],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-search-hero [server]="server()" (serverChange)="server.set($event)" (search)="search($event)" />
    <section id="campeones" class="mx-auto max-w-[1180px] scroll-mt-24 px-4 py-16">
      <div class="grid gap-4 lg:grid-cols-[1fr_320px]">
        @let rotationState = rotation();
        @if (rotationState.status === 'loading') {
          <app-state-panel state="loading" />
        } @else if (rotationState.status === 'error') {
          <app-state-panel
            state="error"
            title="No pudimos cargar la rotación"
            [message]="rotationState.error.message"
            retryable
            (retry)="reload.update((n) => n + 1)"
          />
        } @else {
          <app-champion-rotation-grid [rotation]="rotationState.value" />
        }
        @let statusState = status();
        @if (statusState.status === 'ready') {
          <app-server-status-card [status]="statusState.value" />
        }
      </div>
    </section>
  `,
})
export class HomePage {
  private readonly router = inject(Router);
  private readonly service = inject(HomeService);

  protected readonly server = signal<string>(DEFAULT_SERVER);
  protected readonly reload = signal(0);
  protected readonly rotation = signal<LoadState<ChampionRotation>>(LOADING);
  protected readonly status = signal<LoadState<ServerStatus>>(LOADING);

  constructor() {
    effect((onCleanup) => {
      const server = this.server();
      this.reload();
      const rotation = loadInto(this.rotation, this.service.getRotation(server));
      const status = loadInto(this.status, this.service.getStatus(server));
      onCleanup(() => {
        rotation.unsubscribe();
        status.unsubscribe();
      });
    });
  }

  protected search(value: string): void {
    const riotId = parseRiotId(value, this.server());
    if (riotId) {
      void this.router.navigate(profileRoute(this.server(), riotId.gameName, riotId.tagLine));
    }
  }
}
