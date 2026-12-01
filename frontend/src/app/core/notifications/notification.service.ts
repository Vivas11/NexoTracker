import { Injectable, signal } from '@angular/core';

export type NotificationKind = 'success' | 'error' | 'info';

export interface Notification {
  readonly id: number;
  readonly kind: NotificationKind;
  readonly message: string;
}

/** Transient messages shown by the toast container. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  static readonly AUTO_DISMISS_MS = 5000;

  private readonly items = signal<readonly Notification[]>([]);
  private nextId = 1;

  readonly notifications = this.items.asReadonly();

  success(message: string): void {
    this.show('success', message);
  }

  error(message: string): void {
    this.show('error', message);
  }

  info(message: string): void {
    this.show('info', message);
  }

  dismiss(id: number): void {
    this.items.update((items) => items.filter((item) => item.id !== id));
  }

  private show(kind: NotificationKind, message: string): void {
    // The same message twice (e.g. several requests failing together) is shown once.
    if (this.items().some((item) => item.message === message)) {
      return;
    }
    const id = this.nextId++;
    this.items.update((items) => [...items, { id, kind, message }]);
    setTimeout(() => this.dismiss(id), NotificationService.AUTO_DISMISS_MS);
  }
}
