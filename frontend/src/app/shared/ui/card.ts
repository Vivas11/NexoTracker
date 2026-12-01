import { ChangeDetectionStrategy, Component } from '@angular/core';

/** Surface with the system border and radius. Add padding/layout classes on the element. */
@Component({
  selector: 'app-card',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    class:
      'block rounded-card border border-app-border bg-app-surface shadow-[0_8px_30px_var(--app-shadow)]',
  },
  template: `<ng-content />`,
})
export class Card {}
