import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { winRate } from '../../../shared/lol/format';
import { TierNamePipe } from '../../../shared/lol/lol.pipes';
import { profileRoute } from '../../../shared/lol/servers';
import { RankingEntry, RankingPage } from '../../../shared/models/ranking.models';
import { Badge } from '../../../shared/ui/badge';
import { Card } from '../../../shared/ui/card';

const COLUMNS = 'grid min-w-[760px] grid-cols-[50px_1fr_140px_100px_100px_100px]';

/**
 * Ladder table. Players tracked by NexoTracker link to their profile; the rest show "Ver perfil",
 * which asks the page to import them first (Riot rankings only carry PUUIDs).
 */
@Component({
  selector: 'app-ranking-table',
  imports: [Badge, Card, RouterLink, TierNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="mt-3 overflow-x-auto">
      <div [class]="columns" class="border-b border-app-border px-5 py-3 text-[7px] text-app-muted">
        <span>#</span><span>JUGADOR</span><span>RANGO</span><span>LP</span><span>WIN RATE</span><span>PARTIDAS</span>
      </div>
      @for (entry of ranking().entries; track entry.puuid; let index = $index) {
        @let top = isTop(entry);
        <div
          class="min-h-16 items-center border-b px-5 text-[9px]"
          [class]="columns + (top ? ' border-app-accent bg-app-win-bg' : ' border-app-border hover:bg-app-raised')"
        >
          <b class="font-mono text-app-accent">{{ entry.position ?? index + 1 }}</b>
          <span>
            @if (entry.gameName && entry.tagLine) {
              <a [routerLink]="profile(entry)" class="block font-bold hover:text-app-accent"
                >{{ entry.gameName }}<small class="text-app-muted">#{{ entry.tagLine }}</small></a
              >
            } @else {
              <button
                type="button"
                class="text-[9px] font-bold uppercase text-app-accent hover:underline disabled:opacity-40"
                [disabled]="resolving() === entry.puuid"
                (click)="openPlayer.emit(entry.puuid)"
              >
                {{ resolving() === entry.puuid ? 'Abriendo…' : 'Ver perfil →' }}
              </button>
            }
          </span>
          <app-badge [tone]="top ? 'accent' : 'neutral'"
            >{{ entry.tier | tierName }} {{ isApexTier() ? '' : entry.division }}</app-badge
          >
          <b class="font-mono">{{ entry.leaguePoints }}</b>
          <span class="font-mono text-app-win">{{ winRate(entry.wins, entry.losses) }}%</span>
          <span class="font-mono">{{ entry.wins + entry.losses }}</span>
        </div>
      }
    </app-card>
  `,
})
export class RankingTable {
  readonly ranking = input.required<RankingPage>();
  /** PUUID of the player being opened, if any. */
  readonly resolving = input<string | null>(null);
  readonly openPlayer = output<string>();

  protected readonly columns = COLUMNS;
  protected readonly winRate = winRate;

  protected isTop(entry: RankingEntry): boolean {
    return entry.position !== null && entry.position <= 3;
  }

  protected isApexTier(): boolean {
    return this.ranking().division === null;
  }

  protected profile(entry: RankingEntry): string[] {
    return profileRoute(this.ranking().server, entry.gameName ?? '', entry.tagLine ?? '');
  }
}
