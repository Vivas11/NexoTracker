import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { DurationPipe, QueueNamePipe } from '../../../shared/lol/lol.pipes';
import { LiveGame } from '../../../shared/models/live-game.models';
import { Badge } from '../../../shared/ui/badge';
import { Card } from '../../../shared/ui/card';
import { Icon } from '../../../shared/ui/icon';

/** Game in progress, or a quiet note when the player is not playing. */
@Component({
  selector: 'app-live-game-card',
  imports: [Badge, Card, Icon, DurationPipe, QueueNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="p-5">
      <div class="flex items-center justify-between">
        <span class="text-[8px] font-bold tracking-widest text-app-accent">PARTIDA EN VIVO</span>
        <app-badge [tone]="game() ? 'win' : 'neutral'">{{ game() ? 'En curso' : 'Sin partida' }}</app-badge>
      </div>
      <div class="mt-5 flex items-center gap-3">
        <span
          class="grid size-10 place-items-center rounded-lg border border-app-border bg-app-raised"
          [class.text-app-accent]="!!game()"
          [class.text-app-muted]="!game()"
        >
          <app-icon name="live" />
        </span>
        @if (game(); as live) {
          <div>
            <h3 class="font-bold">{{ live.queueId | queueName: live.gameMode }}</h3>
            <p class="mt-1 text-[8px] text-app-muted">
              {{ live.gameLength | duration }} · {{ live.participants.length }} jugadores
            </p>
          </div>
        } @else {
          <p class="text-[9px] text-app-muted">El jugador no está en una partida ahora mismo.</p>
        }
      </div>
    </app-card>
  `,
})
export class LiveGameCard {
  readonly game = input.required<LiveGame | null>();
}
