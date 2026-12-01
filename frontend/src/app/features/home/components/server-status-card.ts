import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { ServerStatus } from '../../../shared/models/status.models';
import { Badge } from '../../../shared/ui/badge';
import { Card } from '../../../shared/ui/card';
import { Icon } from '../../../shared/ui/icon';

/** Health of the selected server. */
@Component({
  selector: 'app-server-status-card',
  imports: [Badge, Card, Icon],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-card class="p-5">
      <span class="text-[8px] font-bold tracking-widest text-app-accent">ESTADO DEL SERVIDOR</span>
      <div class="mt-5 flex items-center gap-3">
        <span
          class="grid size-10 place-items-center rounded-lg border border-app-border bg-app-raised text-app-accent"
        >
          <app-icon name="live" />
        </span>
        <div>
          <h2 class="text-base font-bold">{{ status().name }}</h2>
          <p class="mt-1 text-[8px] text-app-muted">Servicios de juego y API</p>
        </div>
        <app-badge [tone]="status().healthy ? 'win' : 'loss'">
          {{ status().healthy ? 'Operativo' : 'Incidencia' }}
        </app-badge>
      </div>
      <div class="mt-5 border-t border-app-border pt-4 text-[9px] text-app-muted">
        @if (status().healthy) {
          No se detectaron incidencias activas.
        } @else {
          <ul class="space-y-2">
            @for (issue of issues(); track issue.id) {
              <li>
                <b class="block text-app-text">{{ issue.title }}</b>
                @if (issue.message) {
                  <span class="leading-4">{{ issue.message }}</span>
                }
              </li>
            }
          </ul>
        }
      </div>
    </app-card>
  `,
})
export class ServerStatusCard {
  readonly status = input.required<ServerStatus>();
  protected readonly issues = computed(() => [...this.status().incidents, ...this.status().maintenances]);
}
