import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { MatchDetail, MatchTeam } from '../../../shared/models/match.models';
import { Card } from '../../../shared/ui/card';

const OBJECTIVES: { label: string; key: keyof Pick<MatchTeam, 'dragonKills' | 'baronKills' | 'towerKills' | 'inhibitorKills'> }[] = [
  { label: 'Dragones', key: 'dragonKills' },
  { label: 'Barones', key: 'baronKills' },
  { label: 'Torres', key: 'towerKills' },
  { label: 'Inhibidores', key: 'inhibitorKills' },
];

/** Dragons, barons, towers and inhibitors of both teams. */
@Component({
  selector: 'app-objectives-card',
  imports: [Card],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="p-5">
      <span class="text-[8px] font-bold tracking-widest text-app-accent">OBJETIVOS</span>
      @for (row of rows(); track row.label) {
        <div class="grid grid-cols-[1fr_35px_35px] border-b border-app-border py-4 text-[9px]">
          <span class="text-app-muted">{{ row.label }}</span>
          <b class="text-center font-mono text-app-win">{{ row.blue ?? '-' }}</b>
          <b class="text-center font-mono text-app-loss">{{ row.red ?? '-' }}</b>
        </div>
      }
    </app-card>
  `,
})
export class ObjectivesCard {
  readonly match = input.required<MatchDetail>();

  protected readonly rows = computed(() => {
    const blue = this.match().teams.find((team) => team.teamId === 100);
    const red = this.match().teams.find((team) => team.teamId === 200);
    return OBJECTIVES.map(({ label, key }) => ({ label, blue: blue?.[key], red: red?.[key] }));
  });
}
