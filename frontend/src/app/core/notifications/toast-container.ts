import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Icon } from '../../shared/ui/icon';
import { NotificationService } from './notification.service';

@Component({
  selector: 'app-toast-container',
  imports: [Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="fixed bottom-4 right-4 z-[100] grid w-[min(24rem,calc(100vw-2rem))] gap-2" aria-live="polite">
      @for (notification of service.notifications(); track notification.id) {
        <div
          role="status"
          class="flex items-start gap-3 rounded-card border bg-app-surface p-4 text-[11px] shadow-[0_8px_30px_var(--app-shadow)]"
          [class.border-app-loss]="notification.kind === 'error'"
          [class.border-app-accent]="notification.kind !== 'error'"
        >
          <app-icon
            [name]="notification.kind === 'error' ? 'alert' : 'check'"
            class="shrink-0"
            [class.text-app-loss]="notification.kind === 'error'"
            [class.text-app-accent]="notification.kind !== 'error'"
          />
          <span class="flex-1 leading-5">{{ notification.message }}</span>
          <button
            type="button"
            class="text-app-muted hover:text-app-text"
            aria-label="Cerrar"
            (click)="service.dismiss(notification.id)"
          >
            ×
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastContainer {
  protected readonly service = inject(NotificationService);
}
