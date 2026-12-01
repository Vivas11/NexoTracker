import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationService } from '../../core/notifications/notification.service';
import { LOADING, LoadState, loadInto } from '../../shared/data/load-state';
import { DEFAULT_SERVER, parseRiotId, profileRoute } from '../../shared/lol/servers';
import { RankingPage } from '../../shared/models/ranking.models';
import { Pagination } from '../../shared/ui/pagination';
import { StatePanel } from '../../shared/ui/state-panel';
import { RankingFilters } from './components/ranking-filters';
import { RankingTable } from './components/ranking-table';
import { RankingFilters as Filters, RankingService } from './data/ranking.service';

/** Apex ladders come in pages of 50 (see the backend RankingService). */
const APEX_PAGE_SIZE = 50;

/** Ranked ladder per server, queue, tier and division. */
@Component({
  selector: 'app-rankings-page',
  imports: [Pagination, RankingFilters, RankingTable, StatePanel],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto max-w-[1180px] px-4 py-12">
      <span class="text-[8px] font-bold tracking-widest text-app-accent">CLASIFICACIÓN COMPETITIVA</span>
      <h1 class="mt-2 text-3xl font-bold">Ranking de invocadores</h1>
      <p class="mb-7 mt-1 text-[10px] text-app-muted">Los mejores jugadores por región, cola y rango.</p>
      <app-ranking-filters [filters]="filters()" (filtersChange)="filters.set($event)" (playerSearch)="searchPlayer($event)" />
      @let state = ranking();
      @if (state.status === 'loading') {
        <div class="mt-3"><app-state-panel state="loading" /></div>
      } @else if (state.status === 'error') {
        <div class="mt-3">
          <app-state-panel
            state="error"
            title="No pudimos cargar el ranking"
            [message]="state.error.message"
            retryable
            (retry)="reload.update((n) => n + 1)"
          />
        </div>
      } @else if (state.value.entries.length === 0) {
        <div class="mt-3"><app-state-panel state="empty" message="No hay jugadores en esta página del ranking." /></div>
      } @else {
        <app-ranking-table [ranking]="state.value" [resolving]="resolving()" (openPlayer)="openPlayer($event)" />
        <app-pagination
          [page]="filters().page"
          [totalPages]="totalPages()"
          [hasNext]="state.value.entries.length > 0"
          (pageChange)="goToPage($event)"
        />
      }
    </div>
  `,
})
export class RankingsPage {
  private readonly router = inject(Router);
  private readonly service = inject(RankingService);
  private readonly notifications = inject(NotificationService);

  protected readonly filters = signal<Filters>({
    server: DEFAULT_SERVER,
    queue: 'solo',
    tier: 'CHALLENGER',
    division: 'I',
    page: 1,
  });
  protected readonly reload = signal(0);
  protected readonly ranking = signal<LoadState<RankingPage>>(LOADING);
  protected readonly resolving = signal<string | null>(null);

  /** Known only for apex tiers; below MASTER Riot does not tell how many pages there are. */
  protected readonly totalPages = computed(() => {
    const state = this.ranking();
    const total = state.status === 'ready' ? state.value.totalEntries : null;
    return total === null ? null : Math.max(1, Math.ceil(total / APEX_PAGE_SIZE));
  });

  constructor() {
    effect((onCleanup) => {
      const filters = this.filters();
      this.reload();
      const subscription = loadInto(this.ranking, this.service.getRanking(filters));
      onCleanup(() => subscription.unsubscribe());
    });
  }

  protected goToPage(page: number): void {
    this.filters.update((filters) => ({ ...filters, page }));
  }

  protected searchPlayer(value: string): void {
    const server = this.filters().server;
    const riotId = parseRiotId(value, server);
    if (riotId) {
      void this.router.navigate(profileRoute(server, riotId.gameName, riotId.tagLine));
    }
  }

  protected openPlayer(puuid: string): void {
    const server = this.filters().server;
    this.resolving.set(puuid);
    this.service.resolvePlayer(puuid, server).subscribe({
      next: (profile) => {
        this.resolving.set(null);
        void this.router.navigate(profileRoute(profile.server, profile.name, profile.tag));
      },
      error: (error: Error) => {
        this.resolving.set(null);
        this.notifications.error(error.message);
      },
    });
  }
}
