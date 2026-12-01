import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { rankedQueueLabel, winRate } from '../../../shared/lol/format';
import { TierNamePipe } from '../../../shared/lol/lol.pipes';
import { LeagueEntry } from '../../../shared/models/summoner.models';
import { Card } from '../../../shared/ui/card';
import { Icon } from '../../../shared/ui/icon';

/** Ranked standing in Solo/Duo and Flex. */
@Component({
  selector: 'app-ranked-cards',
  imports: [Card, Icon, TierNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (entries().length === 0) {
      <app-card class="p-5 text-sm text-app-muted">Sin clasificación esta temporada.</app-card>
    } @else {
      <div class="grid gap-3 sm:grid-cols-2 xl:grid-cols-1">
        @for (entry of entries(); track entry.queueType) {
          <app-card class="p-5">
            <div class="flex items-center gap-3">
              <span
                class="grid size-10 place-items-center rounded-full border border-app-accent/30 bg-app-accent/10 text-app-accent"
              >
                <app-icon name="trophy" />
              </span>
              <div>
                <span class="text-[7px] font-bold tracking-widest text-app-muted">{{ queueLabel(entry.queueType) }}</span>
                <h3 class="mt-1 text-base font-bold">{{ entry.tier | tierName }} {{ entry.division }}</h3>
              </div>
              <b class="ml-auto font-mono text-xs">{{ entry.leaguePoints }} LP</b>
            </div>
            <div class="mt-5 grid grid-cols-3 border-t border-app-border pt-4 text-center">
              <span class="text-[8px] text-app-muted"
                >Victorias<b class="mt-1 block font-mono text-app-win">{{ entry.wins }}</b></span
              >
              <span class="text-[8px] text-app-muted"
                >Derrotas<b class="mt-1 block font-mono text-app-loss">{{ entry.losses }}</b></span
              >
              <span class="text-[8px] text-app-muted"
                >Win rate<b class="mt-1 block font-mono text-app-text">{{ winRate(entry.wins, entry.losses) }}%</b></span
              >
            </div>
          </app-card>
        }
      </div>
    }
  `,
})
export class RankedCards {
  readonly entries = input.required<LeagueEntry[]>();

  protected readonly queueLabel = rankedQueueLabel;
  protected readonly winRate = winRate;
}
