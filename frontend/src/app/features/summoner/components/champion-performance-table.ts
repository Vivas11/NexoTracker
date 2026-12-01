import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { ChampionPerformance } from '../../../shared/models/champion.models';
import { Card } from '../../../shared/ui/card';

/** Performance per champion over the player's stored matches. */
@Component({
  selector: 'app-champion-performance-table',
  imports: [Card, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="overflow-hidden">
      <div class="grid grid-cols-4 border-b border-app-border px-4 py-3 text-[7px] text-app-muted">
        <span>CAMPEÓN</span><span>PARTIDAS</span><span>WIN RATE</span><span>KDA</span>
      </div>
      @for (champion of champions(); track champion.championName) {
        <a
          [routerLink]="['/champion', champion.championName]"
          class="grid grid-cols-4 border-b border-app-border px-4 py-3 text-[9px] last:border-b-0 hover:bg-app-raised"
        >
          <b>{{ displayName(champion.championName) }}</b>
          <span>{{ champion.games }}</span>
          <span class="text-app-win">{{ champion.winRate }}%</span>
          <span class="font-mono">{{ champion.kda ?? '-' }}</span>
        </a>
      } @empty {
        <p class="px-4 py-5 text-[9px] text-app-muted">Aún no hay partidas guardadas de este jugador.</p>
      }
    </app-card>
  `,
})
export class ChampionPerformanceTable {
  readonly champions = input.required<ChampionPerformance[]>();

  private readonly dataDragon = inject(DataDragonService);

  protected displayName(id: string): string {
    return this.dataDragon.championById(id)?.name ?? id;
  }
}
