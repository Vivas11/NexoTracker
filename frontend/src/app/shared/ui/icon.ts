import { ChangeDetectionStrategy, Component, input } from '@angular/core';

export type IconName =
  | 'search'
  | 'bolt'
  | 'sun'
  | 'moon'
  | 'refresh'
  | 'trophy'
  | 'swords'
  | 'eye'
  | 'chart'
  | 'live'
  | 'chevron'
  | 'check'
  | 'alert'
  | 'user';

/** Product icons (inline SVG, stroke = current text color). */
@Component({
  selector: 'app-icon',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'contents' },
  template: `
    <svg
      [attr.class]="iconClass()"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
      aria-hidden="true"
    >
      @switch (name()) {
        @case ('search') {
          <circle cx="11" cy="11" r="7" />
          <path d="m20 20-4-4" />
        }
        @case ('bolt') {
          <path d="m13 2-8 12h7l-1 8 8-12h-7l1-8Z" />
        }
        @case ('sun') {
          <circle cx="12" cy="12" r="4" />
          <path
            d="M12 2v2m0 16v2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M2 12h2m16 0h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"
          />
        }
        @case ('moon') {
          <path d="M20 16.5A8 8 0 0 1 7.5 4 8 8 0 1 0 20 16.5Z" />
        }
        @case ('refresh') {
          <path d="M20 7v5h-5" />
          <path d="M19 12a7 7 0 1 0-2 5" />
        }
        @case ('trophy') {
          <path d="M8 4h8v5a4 4 0 0 1-8 0V4Z" />
          <path d="M8 6H4v2c0 2 1 3 4 3m8-5h4v2c0 2-1 3-4 3M12 13v4m-4 3h8" />
        }
        @case ('swords') {
          <path d="m5 3 6 6-3 3-6-7 3-2Zm14 0-6 6 3 3 6-7-3-2Z" />
          <path d="m8 12-4 7 2 2 6-5m4-4 4 7-2 2-6-5" />
        }
        @case ('eye') {
          <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z" />
          <circle cx="12" cy="12" r="2.5" />
        }
        @case ('chart') {
          <path d="M4 19V9m6 10V5m6 14v-7m5 7H2" />
        }
        @case ('live') {
          <circle cx="12" cy="12" r="2" />
          <path d="M7.8 7.8a6 6 0 0 0 0 8.4m8.4 0a6 6 0 0 0 0-8.4" />
        }
        @case ('chevron') {
          <path d="m9 18 6-6-6-6" />
        }
        @case ('check') {
          <path d="m5 12 4 4L19 6" />
        }
        @case ('alert') {
          <circle cx="12" cy="12" r="9" />
          <path d="M12 7v6m0 4h.01" />
        }
        @case ('user') {
          <circle cx="12" cy="8" r="4" />
          <path d="M4 21c.7-4 3.3-6 8-6s7.3 2 8 6" />
        }
      }
    </svg>
  `,
})
export class Icon {
  readonly name = input.required<IconName>();
  /** Classes of the SVG element (size); color comes from the surrounding text. */
  readonly iconClass = input('size-4');
}
