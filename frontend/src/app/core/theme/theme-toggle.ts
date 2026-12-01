import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { Icon } from '../../shared/ui/icon';
import { ThemeService } from './theme.service';

/** Switches between the dark and light themes. */
@Component({
  selector: 'app-theme-toggle',
  imports: [Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <button
      type="button"
      (click)="theme.toggle()"
      [attr.aria-label]="label()"
      [title]="label()"
      class="grid size-9 place-items-center rounded-lg border border-app-border bg-app-surface text-app-muted transition hover:text-app-accent"
    >
      <app-icon [name]="theme.theme() === 'dark' ? 'sun' : 'moon'" />
    </button>
  `,
})
export class ThemeToggle {
  protected readonly theme = inject(ThemeService);
  protected readonly label = computed(() =>
    this.theme.theme() === 'dark' ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro',
  );
}
