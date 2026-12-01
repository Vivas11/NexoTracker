import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { kda, perMinute } from '../../../shared/lol/format';
import { DurationPipe, PositionNamePipe, QueueNamePipe } from '../../../shared/lol/lol.pipes';
import { MatchSummary } from '../../../shared/models/match.models';
import { Badge } from '../../../shared/ui/badge';

/** Match rows tinted by result; each one opens the match. */
@Component({
  selector: 'app-match-history',
  imports: [Badge, RouterLink, DurationPipe, PositionNamePipe, QueueNamePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (matches().length === 0) {
      <div class="rounded-card border border-app-border bg-app-surface p-10 text-center text-sm text-app-muted">
        No hay partidas recientes.
      </div>
    } @else {
      <div class="space-y-2">
        @for (match of matches(); track match.matchId) {
          @let p = match.player;
          <a
            [routerLink]="['/match', match.matchId]"
            class="grid min-h-20 grid-cols-[70px_1fr_65px] items-center gap-3 rounded-lg border p-3 transition hover:brightness-110 md:grid-cols-[85px_150px_100px_70px_1fr_70px]"
            [class]="
              match.remake
                ? 'border-app-border bg-app-raised'
                : p.win
                  ? 'border-app-win/30 bg-app-win-bg'
                  : 'border-app-loss/30 bg-app-loss-bg'
            "
          >
            <div>
              @if (match.remake) {
                <app-badge>Remake</app-badge>
              } @else {
                <app-badge [tone]="p.win ? 'win' : 'loss'">{{ p.win ? 'Victoria' : 'Derrota' }}</app-badge>
              }
              <small class="mt-1 block text-[7px] text-app-muted">
                {{ match.queueId | queueName: match.gameMode }} · {{ match.gameDuration | duration }}
              </small>
            </div>
            <div class="flex items-center gap-2">
              <img
                [src]="dataDragon.championIconUrl(p.championName)"
                alt=""
                class="size-10 rounded-full border border-app-border"
              />
              <span>
                <b class="block text-[10px]">{{ championName(p.championName) }}</b>
                <small class="text-[7px] text-app-muted">{{ p.teamPosition | positionName }}</small>
              </span>
            </div>
            <div class="text-right md:text-left">
              <b class="font-mono text-[10px]">{{ p.kills }} / {{ p.deaths }} / {{ p.assists }}</b>
              <small class="block text-[7px] text-app-muted">{{ kda(p.kills, p.deaths, p.assists).toFixed(2) }} KDA</small>
            </div>
            <div class="hidden md:block">
              <span class="text-[7px] text-app-muted">CS/MIN</span>
              <b class="block font-mono text-[10px]">{{ perMinute(p.creepScore, match.gameDuration) }}</b>
            </div>
            <div class="hidden gap-1 md:flex">
              @for (item of p.items.slice(0, 6); track $index) {
                @if (dataDragon.itemIconUrl(item); as icon) {
                  <img [src]="icon" alt="" class="size-6 rounded border border-app-border" />
                } @else {
                  <span class="size-6 rounded border border-app-border bg-app-bg/40"></span>
                }
              }
            </div>
            <span class="hidden text-right text-[8px] font-bold uppercase text-app-accent md:block">Ver partida →</span>
          </a>
        }
      </div>
    }
  `,
})
export class MatchHistory {
  readonly matches = input.required<MatchSummary[]>();

  protected readonly dataDragon = inject(DataDragonService);
  protected readonly kda = kda;
  protected readonly perMinute = perMinute;

  protected championName(id: string): string {
    return this.dataDragon.championById(id)?.name ?? id;
  }
}
