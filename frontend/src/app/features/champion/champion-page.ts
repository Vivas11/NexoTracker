import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal } from '@angular/core';
import { DataDragonService } from '../../core/data-dragon/data-dragon.service';
import { LOADING, LoadState, loadInto } from '../../shared/data/load-state';
import { thousands } from '../../shared/lol/format';
import { ChampionStats } from '../../shared/models/champion.models';
import { Card } from '../../shared/ui/card';
import { StatePanel } from '../../shared/ui/state-panel';
import { ChampionOverview } from './components/champion-overview';
import { PositionStats } from './components/position-stats';
import { ChampionService } from './data/champion.service';

/** Statistics of a champion computed from the matches stored by NexoTracker. */
@Component({
  selector: 'app-champion-page',
  imports: [Card, ChampionOverview, PositionStats, StatePanel],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto max-w-[1180px] px-4 pb-20">
      @let state = stats();
      @if (state.status === 'loading') {
        <div class="py-12"><app-state-panel state="loading" /></div>
      } @else if (state.status === 'error') {
        <div class="py-12">
          @if (state.error.isNotFound) {
            <app-state-panel
              state="empty"
              [title]="'Aún no hay partidas con ' + displayName()"
              message="Las estadísticas se calculan con las partidas que se consultan en NexoTracker. Busca jugadores que lo usen y vuelve más tarde."
            />
          } @else {
            <app-state-panel
              state="error"
              title="No pudimos cargar el campeón"
              [message]="state.error.message"
              retryable
              (retry)="reload.update((n) => n + 1)"
            />
          }
        </div>
      } @else {
        <app-champion-overview [stats]="state.value" />
        <div class="grid gap-4 py-6 lg:grid-cols-[1fr_340px]">
          <section>
            <span class="text-[8px] font-bold tracking-widest text-app-accent">POSICIONES</span>
            <h2 class="mb-4 mt-1 text-xl font-bold">Rendimiento por rol</h2>
            <app-position-stats [positions]="state.value.positions" />
          </section>
          <app-card class="p-5">
            <span class="text-[8px] font-bold tracking-widest text-app-accent">PROMEDIOS</span>
            @for (row of averages(state.value); track row.label) {
              <div class="flex justify-between border-b border-app-border py-3 text-[9px]">
                <span class="text-app-muted">{{ row.label }}</span>
                <b class="font-mono">{{ row.value }}</b>
              </div>
            }
          </app-card>
        </div>
      }
    </div>
  `,
})
export class ChampionPage {
  /** Route param (`/champion/:championName`): Data Dragon id, e.g. `MonkeyKing`. */
  readonly championName = input.required<string>();

  private readonly service = inject(ChampionService);
  private readonly dataDragon = inject(DataDragonService);

  protected readonly reload = signal(0);
  protected readonly stats = signal<LoadState<ChampionStats>>(LOADING);
  protected readonly displayName = computed(
    () => this.dataDragon.championById(this.championName())?.name ?? this.championName(),
  );

  constructor() {
    effect((onCleanup) => {
      const championName = this.championName();
      this.reload();
      const subscription = loadInto(this.stats, this.service.getStats(championName));
      onCleanup(() => subscription.unsubscribe());
    });
  }

  protected averages(stats: ChampionStats): { label: string; value: string }[] {
    const overall = stats.overall;
    const decimal = (value: number | null) => (value === null ? '-' : value.toFixed(1));
    return [
      { label: 'Kills', value: decimal(overall.avgKills) },
      { label: 'Muertes', value: decimal(overall.avgDeaths) },
      { label: 'Asistencias', value: decimal(overall.avgAssists) },
      { label: 'CS', value: decimal(overall.avgCreepScore) },
      { label: 'Daño', value: thousands(overall.avgDamageToChampions) },
      { label: 'Oro', value: thousands(overall.avgGoldEarned) },
    ];
  }
}
