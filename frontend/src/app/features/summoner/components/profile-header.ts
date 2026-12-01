import { ChangeDetectionStrategy, Component, inject, input, output } from '@angular/core';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { TimeAgoPipe } from '../../../shared/lol/lol.pipes';
import { SummonerProfile } from '../../../shared/models/summoner.models';
import { Button } from '../../../shared/ui/button';

/** Icon, Riot ID, level, last update and the refresh button. */
@Component({
  selector: 'app-profile-header',
  imports: [Button, TimeAgoPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="flex flex-col gap-5 border-b border-app-border py-7 sm:flex-row sm:items-center">
      <div class="flex items-center gap-4">
        <div class="relative">
          <img
            [src]="dataDragon.profileIconUrl(profile().profileIconId)"
            alt=""
            class="size-16 rounded-full border border-app-accent object-cover"
          />
          <span
            class="absolute -bottom-1 left-1/2 -translate-x-1/2 rounded bg-app-raised px-2 py-0.5 font-mono text-[7px]"
          >
            {{ profile().summonerLevel }}
          </span>
        </div>
        <div>
          <h1 class="text-2xl font-bold">
            {{ profile().name }}<span class="ml-1 text-base font-medium text-app-muted">#{{ profile().tag }}</span>
          </h1>
          <p class="mt-1 text-[9px] text-app-muted">
            {{ profile().server }} · Actualizado {{ profile().lastUpdatedAt | timeAgo }}
          </p>
        </div>
      </div>
      <button
        appButton
        variant="secondary"
        icon="refresh"
        type="button"
        class="sm:ml-auto"
        [disabled]="refreshing()"
        (click)="refresh.emit()"
      >
        {{ refreshing() ? 'Actualizando…' : 'Actualizar' }}
      </button>
    </section>
  `,
})
export class ProfileHeader {
  readonly profile = input.required<SummonerProfile>();
  readonly refreshing = input(false);
  readonly refresh = output<void>();

  protected readonly dataDragon = inject(DataDragonService);
}
