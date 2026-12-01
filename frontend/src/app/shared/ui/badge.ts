import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

export type BadgeTone = 'accent' | 'win' | 'loss' | 'warning' | 'neutral';

const TONES: Record<BadgeTone, string> = {
  accent: 'border-app-accent/30 bg-app-accent/10 text-app-accent',
  win: 'border-app-win/30 bg-app-win/10 text-app-win',
  loss: 'border-app-loss/30 bg-app-loss/10 text-app-loss',
  warning: 'border-app-warning/30 bg-app-warning/10 text-app-warning',
  neutral: 'border-app-border bg-app-raised text-app-muted',
};

/** Small semantic label. */
@Component({
  selector: 'app-badge',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <span
      class="inline-flex w-max rounded-md border px-2 py-1 text-[8px] font-extrabold uppercase tracking-[.08em]"
      [class]="toneClasses()"
    >
      <ng-content />
    </span>
  `,
})
export class Badge {
  readonly tone = input<BadgeTone>('neutral');
  protected readonly toneClasses = computed(() => TONES[this.tone()]);
}
