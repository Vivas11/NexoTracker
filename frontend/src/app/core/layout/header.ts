import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { IsActiveMatchOptions, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { DEFAULT_SERVER, parseRiotId, profileRoute } from '../../shared/lol/servers';
import { Icon } from '../../shared/ui/icon';
import { SearchBar } from '../../shared/ui/search-bar';
import { ThemeToggle } from '../theme/theme-toggle';

/** Brand, navigation, quick search and theme switch. */
@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive, Icon, SearchBar, ThemeToggle],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <header class="sticky top-0 z-50 border-b border-app-border bg-app-bg/95 backdrop-blur">
      <div class="mx-auto flex h-[68px] max-w-[1344px] items-center gap-8 px-4 lg:px-8">
        <a routerLink="/" class="flex shrink-0 items-center gap-2.5">
          <span class="grid size-9 place-items-center rounded-lg bg-app-accent text-app-on-accent">
            <app-icon name="bolt" />
          </span>
          <span class="leading-none">
            <b class="font-display text-lg">Nexo<span class="text-app-accent">Tracker</span></b>
            <small class="mt-1 block font-mono text-[6px] tracking-[.2em] text-app-subtle">LOL STATS ENGINE</small>
          </span>
        </a>
        <nav class="hidden h-full items-stretch gap-7 md:flex" aria-label="Principal">
          @for (link of links; track link.label) {
            <a
              [routerLink]="link.path"
              [fragment]="link.fragment"
              routerLinkActive="text-app-text after:absolute after:inset-x-0 after:bottom-0 after:h-0.5 after:bg-app-accent"
              [routerLinkActiveOptions]="activeOptions"
              class="relative flex items-center text-[9px] font-bold uppercase tracking-[.08em] text-app-muted hover:text-app-text"
            >
              {{ link.label }}
            </a>
          }
        </nav>
        <div class="ml-auto hidden xl:block">
          <app-search-bar compact [server]="server()" (serverChange)="server.set($event)" (search)="search($event)" />
        </div>
        <app-theme-toggle class="ml-auto xl:ml-0" />
      </div>
    </header>
  `,
})
export class Header {
  private readonly router = inject(Router);

  protected readonly server = signal<string>(DEFAULT_SERVER);
  /** "Buscar" and "Campeones" share the home page: the fragment tells them apart. */
  protected readonly activeOptions: IsActiveMatchOptions = {
    paths: 'exact',
    queryParams: 'ignored',
    fragment: 'exact',
    matrixParams: 'ignored',
  };
  protected readonly links = [
    { label: 'Buscar', path: '/', fragment: undefined },
    { label: 'Rankings', path: '/rankings', fragment: undefined },
    { label: 'Campeones', path: '/', fragment: 'campeones' },
  ];

  protected search(value: string): void {
    const riotId = parseRiotId(value, this.server());
    if (riotId) {
      void this.router.navigate(profileRoute(this.server(), riotId.gameName, riotId.tagLine));
    }
  }
}
