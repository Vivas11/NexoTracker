import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Button } from '../../shared/ui/button';
import { Card } from '../../shared/ui/card';
import { Icon } from '../../shared/ui/icon';

@Component({
  selector: 'app-not-found-page',
  imports: [Button, Card, Icon, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto max-w-2xl px-4 py-24">
      <app-card class="flex min-h-96 flex-col items-center justify-center p-8 text-center">
        <span class="grid size-16 place-items-center rounded-full border border-app-border bg-app-raised text-app-accent">
          <app-icon name="alert" iconClass="size-7" />
        </span>
        <span class="mt-5 text-[8px] font-bold tracking-widest text-app-accent">ERROR 404</span>
        <h1 class="mt-2 text-3xl font-bold">Esta página no existe</h1>
        <p class="mt-2 max-w-md text-[10px] leading-5 text-app-muted">
          La ruta que buscas cambió o nunca estuvo disponible.
        </p>
        <a appButton routerLink="/" class="mt-6">Volver al inicio</a>
      </app-card>
    </div>
  `,
})
export class NotFoundPage {}
