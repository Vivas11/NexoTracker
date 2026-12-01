import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { APEX_TIERS, TIER_CODES, tierName } from '../../../shared/lol/format';
import { SERVERS } from '../../../shared/lol/servers';
import { Icon } from '../../../shared/ui/icon';
import { RankedQueue, RankingFilters as Filters } from '../data/ranking.service';

const SELECT =
  'h-10 min-w-32 rounded-lg border border-app-border bg-app-bg px-3 text-[9px] text-app-muted disabled:opacity-40';

/** Server, queue, tier and division of the ranking, plus a player search. */
@Component({
  selector: 'app-ranking-filters',
  imports: [Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex gap-3 overflow-x-auto rounded-card border border-app-border bg-app-surface p-3">
      <label class="flex h-10 min-w-52 flex-1 items-center gap-2 rounded-lg border border-app-border bg-app-bg px-3">
        <app-icon name="search" iconClass="size-4 text-app-muted" />
        <input
          #player
          placeholder="Buscar jugador (Nombre#TAG)"
          aria-label="Buscar jugador"
          (keydown.enter)="playerSearch.emit(player.value)"
          class="min-w-0 flex-1 bg-transparent text-[9px] outline-none"
        />
      </label>
      <select #server aria-label="Servidor" [class]="select" (change)="change({ server: server.value })">
        @for (code of servers; track code) {
          <option [value]="code" [selected]="code === filters().server">{{ code }}</option>
        }
      </select>
      <select #queue aria-label="Cola" [class]="select" (change)="changeQueue(queue.value)">
        <option value="solo" [selected]="filters().queue === 'solo'">Solo/Dúo</option>
        <option value="flex" [selected]="filters().queue === 'flex'">Flex</option>
      </select>
      <select #tier aria-label="Rango" [class]="select" (change)="change({ tier: tier.value })">
        @for (code of tiers; track code) {
          <option [value]="code" [selected]="code === filters().tier">{{ tierName(code) }}</option>
        }
      </select>
      <select
        #division
        aria-label="División"
        [class]="select"
        [disabled]="isApex()"
        (change)="change({ division: division.value })"
      >
        @for (code of divisions; track code) {
          <option [value]="code" [selected]="code === filters().division">{{ code }}</option>
        }
      </select>
    </div>
  `,
})
export class RankingFilters {
  readonly filters = input.required<Filters>();
  /** New filters; the page goes back to 1 on every change. */
  readonly filtersChange = output<Filters>();
  readonly playerSearch = output<string>();

  protected readonly select = SELECT;
  protected readonly servers = SERVERS;
  protected readonly tiers = [...TIER_CODES].reverse();
  protected readonly divisions = ['I', 'II', 'III', 'IV'];
  protected readonly tierName = tierName;
  protected readonly isApex = computed(() => APEX_TIERS.includes(this.filters().tier));

  protected change(patch: Partial<Filters>): void {
    this.filtersChange.emit({ ...this.filters(), ...patch, page: 1 });
  }

  protected changeQueue(value: string): void {
    this.change({ queue: value as RankedQueue });
  }
}
