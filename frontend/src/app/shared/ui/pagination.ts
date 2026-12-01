import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';

/**
 * Page control. With `totalPages` it shows up to five numbered pages around the current one; when the
 * total is unknown (`null`), "Siguiente" depends on `hasNext`.
 */
@Component({
  selector: 'app-pagination',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <nav class="mt-5 flex justify-center gap-1" aria-label="Paginación">
      <button
        type="button"
        [disabled]="page() <= 1"
        (click)="pageChange.emit(page() - 1)"
        class="h-8 rounded-md border border-app-border bg-app-surface px-3 text-[9px] text-app-muted disabled:opacity-30"
      >
        Anterior
      </button>
      @for (number of pages(); track number) {
        <button
          type="button"
          [attr.aria-current]="number === page() ? 'page' : null"
          (click)="pageChange.emit(number)"
          class="size-8 rounded-md border text-[9px] font-bold"
          [class]="
            number === page()
              ? 'border-app-accent bg-app-accent text-app-on-accent'
              : 'border-app-border bg-app-surface text-app-muted'
          "
        >
          {{ number }}
        </button>
      }
      <button
        type="button"
        [disabled]="!canGoNext()"
        (click)="pageChange.emit(page() + 1)"
        class="h-8 rounded-md border border-app-border bg-app-surface px-3 text-[9px] text-app-muted disabled:opacity-30"
      >
        Siguiente
      </button>
    </nav>
  `,
})
export class Pagination {
  readonly page = input.required<number>();
  readonly totalPages = input<number | null>(null);
  /** Used when the total is unknown. */
  readonly hasNext = input(false);
  readonly pageChange = output<number>();

  protected readonly canGoNext = computed(() => {
    const total = this.totalPages();
    return total === null ? this.hasNext() : this.page() < total;
  });

  protected readonly pages = computed(() => {
    const total = this.totalPages();
    const last = total ?? (this.hasNext() ? this.page() + 1 : this.page());
    const first = Math.max(1, Math.min(this.page() - 2, last - 4));
    const pages: number[] = [];
    for (let number = first; number <= last && pages.length < 5; number++) {
      pages.push(number);
    }
    return pages;
  });
}
