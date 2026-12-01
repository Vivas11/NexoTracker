import { booleanAttribute, ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { Button } from './button';
import { Card } from './card';
import { Icon } from './icon';
import { Spinner } from './spinner';

export type PanelState = 'loading' | 'empty' | 'error';

/** Full-width loading, empty or error state of a page or section. */
@Component({
  selector: 'app-state-panel',
  imports: [Button, Card, Icon, Spinner],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (state() === 'loading') {
      <app-card class="grid min-h-80 place-items-center p-8">
        <app-spinner label="Cargando datos…" class="flex-col" />
      </app-card>
    } @else {
      <app-card class="flex min-h-80 flex-col items-center justify-center p-8 text-center">
        <span
          class="mb-4 grid size-14 place-items-center rounded-full border border-app-border bg-app-raised text-app-accent"
        >
          <app-icon [name]="state() === 'error' ? 'alert' : 'search'" iconClass="size-6" />
        </span>
        <h2 class="text-xl font-bold">{{ title() || 'Sin resultados' }}</h2>
        <p class="mt-2 max-w-md text-[11px] leading-5 text-app-muted">
          {{ message() || 'No hay datos disponibles para mostrar.' }}
        </p>
        @if (retryable()) {
          <button appButton icon="refresh" type="button" class="mt-5" (click)="retry.emit()">
            Reintentar
          </button>
        }
      </app-card>
    }
  `,
})
export class StatePanel {
  readonly state = input.required<PanelState>();
  readonly title = input<string>();
  readonly message = input<string>();
  /** Shows the "Reintentar" button, which emits {@link retry}. */
  readonly retryable = input(false, { transform: booleanAttribute });
  readonly retry = output<void>();
}
