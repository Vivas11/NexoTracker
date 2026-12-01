import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { ChampionMastery } from '../../../shared/models/summoner.models';
import { Card } from '../../../shared/ui/card';

/** Highest champion masteries. */
@Component({
  selector: 'app-mastery-grid',
  imports: [Card, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="p-5">
      <span class="text-[8px] font-bold tracking-widest text-app-accent">MAESTRÍAS</span>
      @if (items().length === 0) {
        <p class="mt-4 text-[9px] text-app-muted">Sin maestrías registradas.</p>
      } @else {
        <div class="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3 xl:grid-cols-2">
          @for (item of items(); track item.key) {
            <a
              [routerLink]="item.id ? ['/champion', item.id] : null"
              class="flex items-center gap-2 rounded-lg border border-app-border bg-app-raised p-2 hover:border-app-accent"
            >
              @if (item.icon) {
                <img [src]="item.icon" alt="" class="size-9 rounded-full object-cover" />
              }
              <span>
                <b class="block text-[9px]">{{ item.name }}</b>
                <small class="font-mono text-[7px] text-app-muted">{{ item.points }}k pts</small>
              </span>
            </a>
          }
        </div>
      }
    </app-card>
  `,
})
export class MasteryGrid {
  readonly masteries = input.required<ChampionMastery[]>();

  private readonly dataDragon = inject(DataDragonService);

  protected readonly items = computed(() =>
    this.masteries().map((mastery) => {
      const champion = this.dataDragon.champion(mastery.championId);
      return {
        key: mastery.championId,
        id: champion?.id,
        name: champion?.name ?? `#${mastery.championId}`,
        icon: champion ? this.dataDragon.championIconUrl(champion.id) : null,
        points: Math.round(mastery.championPoints / 1000),
      };
    }),
  );
}
