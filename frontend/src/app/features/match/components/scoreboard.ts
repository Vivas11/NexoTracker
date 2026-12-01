import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { thousands } from '../../../shared/lol/format';
import { PositionNamePipe } from '../../../shared/lol/lol.pipes';
import { MatchDetail } from '../../../shared/models/match.models';
import { Badge } from '../../../shared/ui/badge';
import { Card } from '../../../shared/ui/card';

const COLUMNS = 'grid min-w-[850px] grid-cols-[210px_90px_100px_70px_60px_60px_1fr] gap-3';

/** Both teams and their ten players. */
@Component({
  selector: 'app-scoreboard',
  imports: [Badge, Card, PositionNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="overflow-x-auto">
      @for (team of match().teams; track team.teamId) {
        <div>
          <div class="flex min-w-[850px] items-center gap-2 border-b border-app-border px-4 py-4">
            <span class="size-2 rounded-full" [class]="team.teamId === 100 ? 'bg-app-win' : 'bg-app-loss'"></span>
            <b class="text-[10px]">Equipo {{ team.teamId === 100 ? 'azul' : 'rojo' }}</b>
            <app-badge [tone]="team.win ? 'win' : 'loss'">{{ team.win ? 'Victoria' : 'Derrota' }}</app-badge>
            <small class="ml-auto text-[8px] text-app-muted">{{ team.championKills }} asesinatos</small>
          </div>
          <div [class]="columns" class="border-b border-app-border px-4 py-2 text-[7px] text-app-subtle">
            <span>JUGADOR</span><span>KDA</span><span>DAÑO</span><span>ORO</span><span>CS</span><span>VISIÓN</span
            ><span>OBJETOS</span>
          </div>
          @for (player of team.participants; track $index) {
            <div [class]="columns" class="items-center border-b border-app-border px-4 py-2 text-[9px]">
              <div class="flex items-center gap-2">
                <img
                  [src]="dataDragon.championIconUrl(player.championName)"
                  [alt]="player.championName"
                  class="size-8 rounded-full border border-app-border"
                />
                <span>
                  <b class="block"
                    >{{ player.riotIdGameName ?? 'Jugador' }}<small class="text-app-muted"
                      >#{{ player.riotIdTagline ?? '' }}</small
                    ></b
                  >
                  <small class="text-[7px] text-app-muted"
                    >{{ player.teamPosition | positionName }} · Nv. {{ player.champLevel }}</small
                  >
                </span>
              </div>
              <b class="font-mono">{{ player.kills }} / {{ player.deaths }} / {{ player.assists }}</b>
              <span class="font-mono">{{ thousands(player.damageToChampions) }}</span>
              <span class="font-mono">{{ thousands(player.goldEarned) }}</span>
              <span class="font-mono">{{ player.creepScore }}</span>
              <span class="font-mono">{{ player.visionScore }}</span>
              <div class="flex gap-1">
                @for (item of player.items.slice(0, 6); track $index) {
                  @if (dataDragon.itemIconUrl(item); as icon) {
                    <img [src]="icon" alt="" class="size-6 rounded border border-app-border" />
                  } @else {
                    <span class="size-6 rounded border border-app-border bg-app-bg/40"></span>
                  }
                }
              </div>
            </div>
          }
        </div>
      }
    </app-card>
  `,
})
export class Scoreboard {
  readonly match = input.required<MatchDetail>();

  protected readonly dataDragon = inject(DataDragonService);
  protected readonly columns = COLUMNS;
  protected readonly thousands = thousands;
}
