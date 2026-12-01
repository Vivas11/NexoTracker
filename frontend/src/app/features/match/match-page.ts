import { ChangeDetectionStrategy, Component, effect, inject, input, signal } from '@angular/core';
import { LOADING, LoadState, loadInto } from '../../shared/data/load-state';
import { DurationPipe, QueueNamePipe } from '../../shared/lol/lol.pipes';
import { MatchDetail, MatchTeam } from '../../shared/models/match.models';
import { Badge } from '../../shared/ui/badge';
import { StatePanel } from '../../shared/ui/state-panel';
import { ObjectivesCard } from './components/objectives-card';
import { Scoreboard } from './components/scoreboard';
import { MatchService } from './data/match.service';

/** Full match: result, score, scoreboard and objectives. */
@Component({
  selector: 'app-match-page',
  imports: [Badge, DurationPipe, ObjectivesCard, QueueNamePipe, Scoreboard, StatePanel],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto max-w-[1344px] px-4 py-10 lg:px-8">
      @let state = match();
      @if (state.status === 'loading') {
        <app-state-panel state="loading" />
      } @else if (state.status === 'error') {
        @if (state.error.isNotFound) {
          <app-state-panel state="empty" title="Esta partida no existe" message="Comprueba el enlace de la partida." />
        } @else {
          <app-state-panel
            state="error"
            title="No pudimos cargar la partida"
            [message]="state.error.message"
            retryable
            (retry)="reload.update((n) => n + 1)"
          />
        }
      } @else {
        @let detail = state.value;
        @let blue = team(detail, 100);
        @let red = team(detail, 200);
        <header class="mb-6 flex flex-col gap-5 border-b border-app-border pb-6 md:flex-row md:items-center">
          <div>
            @if (detail.remake) {
              <app-badge>Remake</app-badge>
            } @else {
              <app-badge [tone]="blue?.win ? 'win' : 'loss'">
                {{ blue?.win ? 'Victoria azul' : 'Victoria roja' }}
              </app-badge>
            }
            <h1 class="mt-3 text-3xl font-bold">{{ detail.queueId | queueName: detail.gameMode }}</h1>
            <p class="mt-1 text-[9px] text-app-muted">
              {{ detail.matchId }} · {{ detail.gameDuration | duration }} · Parche {{ patch(detail.gameVersion) }}
            </p>
          </div>
          <div class="flex gap-7 md:ml-auto">
            <span class="text-center">
              <b class="block font-mono text-2xl text-app-win">{{ blue?.championKills }}</b>
              <small class="text-[7px] text-app-muted">AZUL</small>
            </span>
            <span class="text-center">
              <b class="block font-mono text-2xl text-app-loss">{{ red?.championKills }}</b>
              <small class="text-[7px] text-app-muted">ROJO</small>
            </span>
          </div>
        </header>
        <div class="grid gap-4 xl:grid-cols-[1fr_280px]">
          <app-scoreboard [match]="detail" />
          <app-objectives-card [match]="detail" />
        </div>
      }
    </div>
  `,
})
export class MatchPage {
  /** Route param (`/match/:matchId`). */
  readonly matchId = input.required<string>();

  private readonly service = inject(MatchService);

  protected readonly reload = signal(0);
  protected readonly match = signal<LoadState<MatchDetail>>(LOADING);

  constructor() {
    effect((onCleanup) => {
      const matchId = this.matchId();
      this.reload();
      const subscription = loadInto(this.match, this.service.getMatch(matchId));
      onCleanup(() => subscription.unsubscribe());
    });
  }

  protected team(detail: MatchDetail, teamId: number): MatchTeam | undefined {
    return detail.teams.find((team) => team.teamId === teamId);
  }

  /** `15.23.712.1234` → `15.23`. */
  protected patch(gameVersion: string): string {
    return gameVersion.split('.').slice(0, 2).join('.');
  }
}
