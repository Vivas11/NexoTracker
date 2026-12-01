import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { rankedQueueLabel, winRate } from '../../../shared/lol/format';
import { TierNamePipe } from '../../../shared/lol/lol.pipes';
import { LeagueEntry, LeaguePeak } from '../../../shared/models/summoner.models';
import { Card } from '../../../shared/ui/card';
import { Icon } from '../../../shared/ui/icon';

/** Apex tiers have a single division: it is not shown. */
const APEX_TIERS = new Set(['MASTER', 'GRANDMASTER', 'CHALLENGER']);

/** Ranked standing in Solo/Duo and Flex, with the highest standing recorded by NexoTracker. */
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
            @let peak = peakOf(entry.queueType);
            @if (peak) {
              <div
                class="mt-4 flex items-center justify-between rounded-lg bg-app-raised px-3 py-2 text-[8px]"
                title="Rango más alto registrado por NexoTracker desde que se sigue este perfil"
              >
                <span class="font-bold tracking-widest text-app-muted">PEAK</span>
                <span>
                  <b>{{ peak.tier | tierName }} {{ divisionOf(peak) }}</b>
                  <span class="ml-1 font-mono text-app-muted">{{ peak.leaguePoints }} LP</span>
                </span>
              </div>
            }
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
  readonly peaks = input<LeaguePeak[]>([]);

  private readonly peaksByQueue = computed(() => new Map(this.peaks().map((peak) => [peak.queueType, peak])));

  protected readonly queueLabel = rankedQueueLabel;
  protected readonly winRate = winRate;

  protected peakOf(queueType: string): LeaguePeak | undefined {
    return this.peaksByQueue().get(queueType);
  }

  protected divisionOf(peak: LeaguePeak): string {
    return APEX_TIERS.has(peak.tier) ? '' : peak.division;
  }
}
