import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-footer',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <footer class="border-t border-app-border bg-app-bg">
      <div class="mx-auto grid max-w-[1240px] gap-10 px-5 py-12 md:grid-cols-[1fr_160px_160px]">
        <div>
          <b class="font-display text-lg">Nexo<span class="text-app-accent">Tracker</span></b>
          <p class="mt-3 max-w-sm text-[9px] leading-4 text-app-muted">
            Datos claros para jugar mejor. Analiza tus partidas y entiende tu rendimiento.
          </p>
        </div>
        <div class="flex flex-col gap-2 text-[9px] text-app-muted">
          <b class="mb-1 text-[8px] tracking-widest text-app-accent">PLATAFORMA</b>
          <a routerLink="/rankings" class="hover:text-app-text">Rankings</a>
          <a routerLink="/" fragment="campeones" class="hover:text-app-text">Campeones</a>
        </div>
        <div class="flex flex-col gap-2 text-[9px] text-app-muted">
          <b class="mb-1 text-[8px] tracking-widest text-app-accent">INFORMACIÓN</b>
          <span>Privacidad</span>
          <span>Términos</span>
        </div>
      </div>
      <div class="border-t border-app-border px-5 py-5 text-center text-[7px] text-app-subtle">
        NexoTracker no está avalado por Riot Games.
      </div>
    </footer>
  `,
})
export class Footer {}
