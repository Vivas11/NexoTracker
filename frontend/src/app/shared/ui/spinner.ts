import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Accessible loading indicator. */
@Component({
  selector: 'app-spinner',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'inline-flex items-center gap-2 text-[9px] text-app-muted', role: 'status' },
  template: `
    <i class="block size-5 animate-spin rounded-full border-2 border-app-border border-t-app-accent"></i>
    <span>{{ label() }}</span>
  `,
})
export class Spinner {
  readonly label = input('Cargando');
}
