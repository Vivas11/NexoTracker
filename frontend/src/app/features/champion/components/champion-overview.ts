import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { QueueNamePipe } from '../../../shared/lol/lol.pipes';
import { ChampionStats } from '../../../shared/models/champion.models';
import { Badge } from '../../../shared/ui/badge';

/** Portrait, name and headline numbers of a champion. */
@Component({
  selector: 'app-champion-overview',
  imports: [Badge, DecimalPipe, QueueNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @let overall = stats().overall;
    <header class="flex flex-col gap-5 border-b border-app-border py-8 md:flex-row md:items-center">
      <img
        [src]="dataDragon.championIconUrl(overall.championName)"
        alt=""
        class="size-20 rounded-full border border-app-accent object-cover"
      />
      <div>
        <app-badge tone="accent">{{ stats().sampleMatches | number }} partidas analizadas</app-badge>
        <h1 class="mt-2 text-3xl font-bold">{{ displayName() }}</h1>
        <p class="text-[9px] text-app-muted">
          Parche {{ dataDragon.patch() }} ·
          {{ stats().queueId === null ? 'Todas las colas' : (stats().queueId | queueName) }}
        </p>
      </div>
      <div class="grid grid-cols-2 gap-6 md:ml-auto md:grid-cols-4">
        @for (metric of metrics(); track metric.label) {
          <span>
            <small class="block text-[7px] uppercase text-app-muted">{{ metric.label }}</small>
            <b class="mt-1 block font-mono text-sm text-app-accent">{{ metric.value }}</b>
          </span>
        }
      </div>
    </header>
  `,
})
export class ChampionOverview {
  readonly stats = input.required<ChampionStats>();

  protected readonly dataDragon = inject(DataDragonService);

  protected readonly displayName = computed(() => {
    const id = this.stats().overall.championName;
    return this.dataDragon.championById(id)?.name ?? id;
  });

  protected readonly metrics = computed(() => {
    const { overall, pickRate } = this.stats();
    return [
      { label: 'Win rate', value: `${overall.winRate}%` },
      { label: 'Pick rate', value: `${pickRate}%` },
      { label: 'KDA', value: overall.kda?.toFixed(2) ?? '-' },
      { label: 'Partidas', value: overall.games.toLocaleString('es') },
    ];
  });
}
