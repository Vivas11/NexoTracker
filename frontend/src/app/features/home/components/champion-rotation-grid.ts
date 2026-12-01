import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { ChampionRotation } from '../../../shared/models/champion.models';
import { Card } from '../../../shared/ui/card';

/** Weekly free champion rotation. */
@Component({
  selector: 'app-champion-rotation-grid',
  imports: [Card, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="p-5">
      <div class="mb-5">
        <span class="text-[8px] font-bold tracking-widest text-app-accent">ROTACIÓN GRATUITA</span>
        <h2 class="mt-1 text-xl font-bold">Campeones de esta semana</h2>
      </div>
      <div class="grid grid-cols-3 gap-3 sm:grid-cols-5">
        @for (champion of champions(); track champion.key) {
          <a [routerLink]="['/champion', champion.id]" class="group text-center">
            <img
              [src]="dataDragon.championIconUrl(champion.id)"
              [alt]="champion.name"
              class="aspect-square w-full rounded-lg border border-app-border object-cover transition group-hover:border-app-accent"
            />
            <b class="mt-2 block text-[9px]">{{ champion.name }}</b>
          </a>
        }
      </div>
    </app-card>
  `,
})
export class ChampionRotationGrid {
  readonly rotation = input.required<ChampionRotation>();

  protected readonly dataDragon = inject(DataDragonService);
  /** Champions missing from the Data Dragon catalog (brand-new releases) are skipped. */
  protected readonly champions = computed(() =>
    this.rotation()
      .freeChampionIds.map((key) => this.dataDragon.champion(key))
      .filter((champion) => champion !== undefined),
  );
}
