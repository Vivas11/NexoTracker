import { ChangeDetectionStrategy, Component, inject, input, output } from '@angular/core';
import { DataDragonService } from '../../../core/data-dragon/data-dragon.service';
import { Badge } from '../../../shared/ui/badge';
import { SearchBar } from '../../../shared/ui/search-bar';

/** Hero and main Riot ID search. */
@Component({
  selector: 'app-search-hero',
  imports: [Badge, SearchBar],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="relative overflow-hidden border-b border-app-border px-4 py-24 text-center md:py-32">
      <div
        class="absolute left-1/2 top-8 -z-0 h-96 w-[760px] -translate-x-1/2 rounded-full bg-app-accent/10 blur-3xl"
      ></div>
      <div class="relative z-10 mx-auto flex max-w-4xl flex-col items-center">
        <app-badge tone="accent">Estadísticas en tiempo real</app-badge>
        <h1 class="mt-5 font-display text-4xl font-extrabold leading-[1.05] md:text-6xl">
          Entiende cada partida.<br /><span class="text-app-accent">Mejora la siguiente.</span>
        </h1>
        <p class="mt-5 max-w-xl text-sm leading-6 text-app-muted">
          Busca cualquier Riot ID para consultar su perfil, rango, maestrías e historial competitivo.
        </p>
        <div class="mt-8 w-full max-w-3xl">
          <app-search-bar [server]="server()" (serverChange)="serverChange.emit($event)" (search)="search.emit($event)" />
        </div>
        <div class="mt-5 flex flex-wrap justify-center gap-4 text-[8px] uppercase tracking-wider text-app-muted">
          <span><b class="font-mono text-app-text">{{ dataDragon.patch() }}</b> parche</span>
        </div>
      </div>
    </section>
  `,
})
export class SearchHero {
  readonly server = input.required<string>();
  readonly serverChange = output<string>();
  readonly search = output<string>();

  protected readonly dataDragon = inject(DataDragonService);
}
