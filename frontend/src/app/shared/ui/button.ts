import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { Icon, IconName } from './icon';

export type ButtonVariant = 'primary' | 'secondary' | 'ghost';

const VARIANTS: Record<ButtonVariant, string> = {
  primary: 'border-app-accent bg-app-accent text-app-on-accent hover:bg-app-accent-hover',
  secondary: 'border-app-border bg-transparent text-app-text hover:bg-app-raised',
  ghost: 'border-transparent bg-transparent text-app-muted hover:text-app-text',
};

const BASE =
  'inline-flex h-9 items-center justify-center gap-2 rounded-lg border px-4 text-[10px] font-bold uppercase ' +
  'tracking-[.06em] transition disabled:cursor-not-allowed disabled:opacity-40';

/** Native button (or link) with the product style: `<button appButton variant="secondary">`. */
@Component({
  selector: 'button[appButton], a[appButton]',
  imports: [Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '[class]': 'classes()' },
  template: `
    @if (icon(); as name) {
      <app-icon [name]="name" />
    }
    <ng-content />
  `,
})
export class Button {
  readonly variant = input<ButtonVariant>('primary');
  readonly icon = input<IconName>();
  protected readonly classes = computed(() => `${BASE} ${VARIANTS[this.variant()]}`);
}
