import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { PositionNamePipe } from '../../../shared/lol/lol.pipes';
import { PositionStats as Position } from '../../../shared/models/champion.models';
import { Card } from '../../../shared/ui/card';

/** Games, win rate and play rate of a champion per position. */
@Component({
  selector: 'app-position-stats',
  imports: [Card, PositionNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="grid gap-3 sm:grid-cols-2">
      @for (position of positions(); track position.position) {
        <app-card class="p-5">
          <span class="text-[8px] font-bold uppercase tracking-widest text-app-accent">{{
            position.position | positionName
          }}</span>
          <div class="mt-5 grid grid-cols-3 text-center">
            <span class="text-[7px] text-app-muted"
              >Partidas<b class="mt-1 block font-mono text-app-text">{{ position.games.toLocaleString('es') }}</b></span
            >
            <span class="text-[7px] text-app-muted"
              >Win rate<b class="mt-1 block font-mono text-app-win">{{ position.winRate }}%</b></span
            >
            <span class="text-[7px] text-app-muted"
              >Play rate<b class="mt-1 block font-mono text-app-text">{{ position.playRate }}%</b></span
            >
          </div>
        </app-card>
      }
    </div>
  `,
})
export class PositionStats {
  readonly positions = input.required<Position[]>();
}
